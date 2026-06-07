package com.namchantran.carshop.api.admin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import com.namchantran.carshop.dto.SanPhamDto;
import com.namchantran.carshop.dto.SearchSanPhamObject;
import com.namchantran.carshop.entities.ResponseObject;
import com.namchantran.carshop.entities.SanPham;
import com.namchantran.carshop.service.SanPhamService;
import com.namchantran.carshop.validator.SanPhamDtoValidator;

@RestController
@RequestMapping("api/san-pham")
public class SanPhamApi {

	private static final Logger log = LoggerFactory.getLogger(SanPhamApi.class);

	@Autowired
	private SanPhamDtoValidator validator;

	@Autowired
	private SanPhamService sanPhamService;

	@InitBinder("sanPhamDto")
	protected void initialiseBinder(WebDataBinder binder) {
		binder.setValidator(validator);
	}

	// Lấy tất cả sản phẩm theo bộ lọc tiêu chí (Danh mục, Hãng, Giá...)
	@GetMapping("/all")
	public Page<SanPham> getAllSanPhamByFilter(@RequestParam(defaultValue = "1") int page,
	                                           @RequestParam String danhMucId, @RequestParam String hangSXId, @RequestParam String donGia, @RequestParam String sapXepTheoGia) {
		SearchSanPhamObject searchObject = new SearchSanPhamObject();
		searchObject.setDanhMucId(danhMucId);
		searchObject.setHangSXId(hangSXId);
		searchObject.setDonGia(donGia);
		searchObject.setSapXepTheoGia(sapXepTheoGia);

		return sanPhamService.getAllSanPhamByFilter(searchObject, page - 1, 10);
	}

	// Lấy danh sách sản phẩm mới nhất hiển thị ngoài trang chủ
	@GetMapping("/products")
	public List<SanPham> getLatestSanPham(){
		return sanPhamService.getLatestSanPham();
	}

	// Lấy chi tiết sản phẩm ô tô theo ID
	@GetMapping("/{id}")
	public SanPham getSanPhamById(@PathVariable long id) {
		return sanPhamService.getSanPhamById(id);
	}

	// Tìm kiếm sản phẩm theo tên (Dành cho Admin)
	@GetMapping("/")
	public Page<SanPham> getSanPhamByTen(@RequestParam String tenSanPham, @RequestParam(defaultValue = "1") int page) {
		return sanPhamService.getSanPhamByTenSanPhamForAdmin(tenSanPham, page - 1, 10);
	}

	// Lưu sản phẩm mới vào database
	@PostMapping(value = "/save")
	public ResponseObject addSanPham(@ModelAttribute @Valid SanPhamDto newSanPhamDto, BindingResult result,
	                                 HttpServletRequest request) {

		ResponseObject ro = new ResponseObject();

		if (result.hasErrors()) {
			// FIX LỖI: Thêm merge function (v1, v2) -> v1 nhằm loại bỏ lỗi Duplicate Key gây sập server
			Map<String, String> errors = result.getFieldErrors().stream()
					.collect(Collectors.toMap(
							FieldError::getField,
							FieldError::getDefaultMessage,
							(existing, replacement) -> existing
					));
			ro.setErrorMessages(errors);
			ro.setStatus("fail");
		} else {
			SanPham sp = sanPhamService.save(newSanPhamDto);
			ro.setData(sp);
			saveImageForProduct(sp, newSanPhamDto, request);
			ro.setStatus("success");
		}
		return ro;
	}

	// BỔ SUNG: API Cập nhật/Sửa đổi thông tin xe ô tô
	@PostMapping(value = "/update")
	public ResponseObject updateSanPham(@ModelAttribute @Valid SanPhamDto editSanPhamDto, BindingResult result,
	                                    HttpServletRequest request) {

		ResponseObject ro = new ResponseObject();

		if (result.hasErrors()) {
			Map<String, String> errors = result.getFieldErrors().stream()
					.collect(Collectors.toMap(
							FieldError::getField,
							FieldError::getDefaultMessage,
							(existing, replacement) -> existing
					));
			ro.setErrorMessages(errors);
			ro.setStatus("fail");
		} else {
			// Thực hiện cập nhật thông tin xe thông qua Service của bạn
			SanPham sp = sanPhamService.update(editSanPhamDto); // Đảm bảo trong SanPhamService đã viết hàm update này
			ro.setData(sp);

			// Nếu người dùng có upload ảnh mới thì lưu đè ảnh cũ
			if (editSanPhamDto.getHinhAnh() != null && !editSanPhamDto.getHinhAnh().isEmpty()) {
				saveImageForProduct(sp, editSanPhamDto, request);
			}
			ro.setStatus("success");
		}
		return ro;
	}

	// Xóa xe ô tô theo ID
	@DeleteMapping("/delete/{id}")
	public String deleteSanPham(@PathVariable long id) {
		sanPhamService.deleteById(id);
		return "OK !";
	}

	// Hàm lưu ảnh sản phẩm vào thư mục cứng an toàn
	public void saveImageForProduct(SanPham sp, SanPhamDto dto, HttpServletRequest request) {
		MultipartFile productImage = dto.getHinhAnh();

		if (productImage != null && !productImage.isEmpty()) {
			try {
				// FIX LỖI MẤT ẢNH: Tạo đường dẫn cứng trong thư mục project hoặc thư mục tĩnh cố định
				String rootDirectory = request.getSession().getServletContext().getRealPath("/");
				Path dirPath = Paths.get(rootDirectory + "/resources/images/");

				// Tự động tạo thư mục nếu chưa tồn tại, tránh lỗi FileNotFoundException
				if (!Files.exists(dirPath)) {
					Files.createDirectories(dirPath);
				}

				Path path = Paths.get(dirPath.toString() + File.separator + sp.getId() + ".png");
				productImage.transferTo(new File(path.toString()));
				log.info("Ảnh được lưu thành công tại: {}", path.toString());

			} catch (IOException ex) {
				ex.printStackTrace();
				throw new RuntimeException("Lưu ảnh sản phẩm thất bại do lỗi hệ thống tập tin", ex);
			}
		}
	}
}
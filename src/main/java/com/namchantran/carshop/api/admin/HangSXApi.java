package com.namchantran.carshop.api.admin;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.namchantran.carshop.entities.HangSanXuat;
import com.namchantran.carshop.entities.ResponseObject;
import com.namchantran.carshop.service.HangSanXuatService;

@RestController
@RequestMapping("/api/nhan-hieu")
public class HangSXApi {

	@Autowired
	private HangSanXuatService service;

	// Lấy danh sách hãng sản xuất có phân trang (Dùng cho trang quản trị Admin)
	@GetMapping("/all")
	public Page<HangSanXuat> getAllHangSanXuat(@RequestParam(defaultValue = "1") int page) {
		return service.getALlHangSX(page - 1, 6);
	}

	// BỔ SUNG: Lấy TOÀN BỘ danh sách hãng sản xuất không phân trang (Dùng đổ ra Trang chủ / Dropdown select khi thêm xe)
	@GetMapping("/allForReal")
	public List<HangSanXuat> getRealAllHangSanXuat() {
		return service.getALlHangSX(); // Đảm bảo trong HangSanXuatService của bạn đã có hàm trả về List<HangSanXuat>
	}

	// Lấy chi tiết một nhãn hiệu theo ID
	@GetMapping("/{id}")
	public HangSanXuat getHangSanXuatById(@PathVariable long id) {
		return service.getHSXById(id);
	}

	// Thêm mới hãng sản xuất
	@PostMapping(value = "/save")
	public ResponseObject addHangSanXuat(@RequestBody @Valid HangSanXuat newHangSanXuat, BindingResult result) {
		ResponseObject ro = new ResponseObject();

		if (result.hasErrors()) {
			// FIX LỖI: Thêm merge function (ap1, ap2) -> ap1 để tránh nổ lỗi sập server khi trùng trường validation
			Map<String, String> errors = result.getFieldErrors().stream()
					.collect(Collectors.toMap(
							FieldError::getField,
							FieldError::getDefaultMessage,
							(existingValue, newValue) -> existingValue
					));
			ro.setErrorMessages(errors);
			ro.setStatus("fail");
		} else {
			service.save(newHangSanXuat);
			ro.setData(newHangSanXuat);
			ro.setStatus("success");
		}
		return ro;
	}

	// Cập nhật thông tin hãng sản xuất
	@PutMapping(value = "/update")
	public ResponseObject updateHangSanXuat(@RequestBody @Valid HangSanXuat editHangSanXuat, BindingResult result) {
		ResponseObject ro = new ResponseObject();

		if (result.hasErrors()) {
			// FIX LỖI: Tránh Duplicate Key IllegalStateException
			Map<String, String> errors = result.getFieldErrors().stream()
					.collect(Collectors.toMap(
							FieldError::getField,
							FieldError::getDefaultMessage,
							(existingValue, newValue) -> existingValue
					));
			ro.setErrorMessages(errors);
			ro.setStatus("fail");
		} else {
			service.update(editHangSanXuat);
			ro.setData(editHangSanXuat);
			ro.setStatus("success");
		}
		return ro;
	}

	// Xóa hãng sản xuất
	@DeleteMapping("/delete/{id}")
	public String deleteHangSanXuat(@PathVariable long id) {
		service.deleteById(id);
		return "OK !";
	}
}
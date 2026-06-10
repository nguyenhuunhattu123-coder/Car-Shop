package com.namchantran.carshop.api.admin;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest; // Import PageRequest chuẩn
import org.springframework.ui.Model;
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

import com.namchantran.carshop.dto.TaiKhoanDTO;
import com.namchantran.carshop.entities.NguoiDung;
import com.namchantran.carshop.entities.ResponseObject;
import com.namchantran.carshop.entities.VaiTro;
import com.namchantran.carshop.service.NguoiDungService;
import com.namchantran.carshop.service.VaiTroService;

@RestController
@RequestMapping("/api/tai-khoan")
public class TaiKhoanApi {

	@Autowired
	private NguoiDungService nguoiDungService;

	@Autowired
	private VaiTroService vaiTroService;

	// Lấy danh sách người dùng theo vai trò (Đồng bộ cấu trúc Pageable chuẩn với Service)
	@GetMapping("/all")
	public Page<NguoiDung> getNguoiDungByVaiTro(@RequestParam(value = "tenVaiTro", required = false) String tenVaiTro,
	                                            @RequestParam(defaultValue = "1") int page) {
		Set<VaiTro> vaiTro = new HashSet<>();
		if (tenVaiTro == null || tenVaiTro.isEmpty()) {
			tenVaiTro = "ROLE_ADMIN";
		}
		VaiTro vt = vaiTroService.findByTenVaiTro(tenVaiTro);

		if (vt != null) {
			vaiTro.add(vt);
		}

		// FIX LỖI: Tính toán index trang an toàn (không để âm)
		int pageIndex = page - 1 < 0 ? 0 : page - 1;

		// FIX LỖI INCOMPATIBLE TYPES: Bọc pageIndex và kích thước trang (ví dụ: 6) vào PageRequest.of()
		return nguoiDungService.getNguoiDungByVaiTro(vaiTro, PageRequest.of(pageIndex, 6));
	}

	// API: Thêm mới tài khoản người dùng
	@PostMapping("/save")
	public ResponseObject saveTaiKhoan(@RequestBody @Valid TaiKhoanDTO dto, BindingResult result, Model model) {

		ResponseObject ro = new ResponseObject();

		// Kiểm tra trùng lặp email đăng ký
		if(dto.getEmail() != null && nguoiDungService.findByEmail(dto.getEmail()) != null) {
			result.rejectValue("email", "error.email", "Email này đã được đăng ký trong hệ thống");
		}

		// Kiểm tra mật khẩu nhắc lại trùng khớp
		if(dto.getPassword() != null && !dto.getConfirmPassword().equals(dto.getPassword())) {
			result.rejectValue("confirmPassword", "error.confirmPassword", "Mật khẩu nhập lại không trùng khớp");
		}

		if (result.hasErrors()) {
			setErrorsForResponseObject(result, ro);
		} else {
			nguoiDungService.saveUserForAdmin(dto);
			ro.setStatus("success");
		}
		return ro;
	}

	// API Cập nhật thông tin tài khoản
	@PutMapping("/update")
	public ResponseObject updateTaiKhoan(@RequestBody @Valid TaiKhoanDTO dto, BindingResult result) {
		ResponseObject ro = new ResponseObject();

		if (result.hasErrors()) {
			setErrorsForResponseObject(result, ro);
		} else {
			nguoiDungService.updateUserForAdmin(dto);
			ro.setStatus("success");
		}
		return ro;
	}

	// Xóa tài khoản theo ID người dùng
	@DeleteMapping("/delete/{id}")
	public String deleteTaiKhoan(@PathVariable long id) {
		nguoiDungService.deleteById(id);
		return "Xóa thành công tài khoản!";
	}

	// Hàm đóng gói lỗi validation trả về Client JSON
	public void setErrorsForResponseObject(BindingResult result, ResponseObject object) {
		Map<String, String> errors = result.getFieldErrors().stream()
				.collect(Collectors.toMap(
						FieldError::getField,
						FieldError::getDefaultMessage,
						(existing, replacement) -> existing
				));

		object.setErrorMessages(errors);
		object.setStatus("fail");

		errors.forEach((key, value) -> System.out.println(key + ": " + value));
	}
}
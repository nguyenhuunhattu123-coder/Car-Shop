package com.namchantran.carshop.api.admin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.namchantran.carshop.dto.PasswordDTO;
import com.namchantran.carshop.entities.NguoiDung;
import com.namchantran.carshop.entities.ResponseObject;
import com.namchantran.carshop.service.NguoiDungService;

@RestController
@RequestMapping("/api/profile")
public class ProfileApi {

	@Autowired
	private NguoiDungService nguoiDungService;

	@Autowired
	private BCryptPasswordEncoder passwordEncoder;

	// FIX LỖI BẢO MẬT: Kiểm tra quyền xem thông tin cá nhân
	@GetMapping("/{id}")
	public NguoiDung getNguoiDungById(@PathVariable long id, HttpServletRequest request) {
		NguoiDung currentUser = getSessionUser(request);

		// Nếu không tìm thấy session hoặc cố tình xem ID của người khác -> Từ chối trả dữ liệu
		if (currentUser == null || currentUser.getId() != id) {
			return null;
		}
		return currentUser;
	}

	@PostMapping("/doiMatKhau")
	public ResponseObject changePass(@RequestBody @Valid PasswordDTO dto, BindingResult result,
	                                 HttpServletRequest request) {

		ResponseObject ro = new ResponseObject();
		NguoiDung currentUser = getSessionUser(request);

		// FIX LỖI: Kiểm tra nếu mất Session thì yêu cầu đăng nhập lại, không để sập code
		if (currentUser == null) {
			Map<String, String> errors = new HashMap<>();
			errors.put("session", "Phiên làm việc đã hết hạn, vui lòng đăng nhập lại!");
			ro.setErrorMessages(errors);
			ro.setStatus("fail");
			return ro;
		}

		// Kiểm tra mật khẩu cũ đúng hay sai
		if (!passwordEncoder.matches(dto.getOldPassword(), currentUser.getPassword())) {
			result.rejectValue("oldPassword", "error.oldPassword", "Mật khẩu cũ không đúng");
		}

		// Kiểm tra mật khẩu mới và xác nhận mật khẩu mới có trùng khớp không
		if (dto.getNewPassword() != null && !dto.getNewPassword().equals(dto.getConfirmNewPassword())) {
			result.rejectValue("confirmNewPassword", "error.confirmNewPassword", "Nhắc lại mật khẩu mới không đúng");
		}

		// Xử lý gom lỗi trả về cho Frontend
		if (result.hasErrors()) {
			Map<String, String> errors = new HashMap<>();
			List<FieldError> errorsList = result.getFieldErrors();
			for (FieldError error : errorsList) {
				errors.put(error.getField(), error.getDefaultMessage());
			}
			ro.setErrorMessages(errors);
			ro.setStatus("fail");
		} else {
			// Lưu mật khẩu mới vào cơ sở dữ liệu
			nguoiDungService.changePass(currentUser, dto.getNewPassword());

			// Cập nhật lại thông tin mật khẩu mới vào chính Session hiện tại để các thao tác sau không bị lỗi
			currentUser.setPassword(passwordEncoder.encode(dto.getNewPassword()));
			request.getSession().setAttribute("loggedInUser", currentUser);

			ro.setStatus("success");
		}

		return ro;
	}

	// FIX LỖI CRASH: Hàm lấy thông tin user từ Session một cách an toàn và tối ưu
	public NguoiDung getSessionUser(HttpServletRequest request) {
		NguoiDung user = (NguoiDung) request.getSession().getAttribute("loggedInUser");
		if (user == null) {
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().toString().equals("anonymousUser")) {
				user = nguoiDungService.findByEmail(auth.getName());
				request.getSession().setAttribute("loggedInUser", user);
			}
		}
		return user;
	}
}
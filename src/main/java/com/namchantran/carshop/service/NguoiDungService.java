package com.namchantran.carshop.service;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable; // Bổ sung import để phân trang chuẩn

import com.namchantran.carshop.dto.TaiKhoanDTO;
import com.namchantran.carshop.entities.NguoiDung;
import com.namchantran.carshop.entities.VaiTro;

public interface NguoiDungService {

	NguoiDung findByEmail(String email);

	NguoiDung findByConfirmationToken(String confirmationToken);

	NguoiDung saveUserForMember(NguoiDung nd);

	NguoiDung findById(long id);

	NguoiDung updateUser(NguoiDung nd);

	void changePass(NguoiDung nd, String newPass);

	// Chuẩn hóa dùng Pageable thay vì int page để tương thích với Spring Data JPA ở tầng Repository
	Page<NguoiDung> getNguoiDungByVaiTro(Set<VaiTro> vaiTro, Pageable pageable);

	List<NguoiDung> getNguoiDungByVaiTro(Set<VaiTro> vaiTro);

	NguoiDung saveUserForAdmin(TaiKhoanDTO dto);

	// BỔ SUNG: Hàm này giúp sửa lỗi gạch đỏ biên dịch tại TaiKhoanApi
	void updateUserForAdmin(TaiKhoanDTO dto);

	void deleteById(long id);
}
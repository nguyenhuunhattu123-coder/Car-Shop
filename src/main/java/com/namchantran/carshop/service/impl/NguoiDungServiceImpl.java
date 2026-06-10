package com.namchantran.carshop.service.impl;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.namchantran.carshop.dto.TaiKhoanDTO;
import com.namchantran.carshop.entities.NguoiDung;
import com.namchantran.carshop.entities.VaiTro;
import com.namchantran.carshop.repository.NguoiDungRepository;
import com.namchantran.carshop.repository.VaiTroRepository;
import com.namchantran.carshop.service.NguoiDungService;

@Service
@Transactional
public class NguoiDungServiceImpl implements NguoiDungService {

	@Autowired
	private NguoiDungRepository nguoiDungRepo;

	@Autowired
	private VaiTroRepository vaiTroRepo;

	@Autowired
	@Lazy
	private BCryptPasswordEncoder bCryptPasswordEncoder;

	@Override
	public NguoiDung findByEmail(String email) {
		return nguoiDungRepo.findByEmail(email);
	}

	@Override
	public NguoiDung findByConfirmationToken(String confirmationToken) {
		return null;
	}

	@Override
	public NguoiDung saveUserForMember(NguoiDung nd) {
		nd.setPassword(bCryptPasswordEncoder.encode(nd.getPassword()));
		Set<VaiTro> setVaiTro = new HashSet<>();
		setVaiTro.add(vaiTroRepo.findByTenVaiTro("ROLE_MEMBER"));
		nd.setVaiTro(setVaiTro);
		return nguoiDungRepo.save(nd);
	}

	@Override
	public NguoiDung findById(long id) {
		return nguoiDungRepo.findById(id).orElse(null);
	}

	@Override
	public NguoiDung updateUser(NguoiDung nd) {
		return nguoiDungRepo.save(nd);
	}

	@Override
	public void changePass(NguoiDung nd, String newPass) {
		nd.setPassword(bCryptPasswordEncoder.encode(newPass));
		nguoiDungRepo.save(nd);
	}

	// CHUẨN HÓA PHÂN TRANG: Ghi đè chính xác hàm dùng Pageable từ Interface NguoiDungService
	@Override
	public Page<NguoiDung> getNguoiDungByVaiTro(Set<VaiTro> vaiTro, Pageable pageable) {
		Page<NguoiDung> pageResult = nguoiDungRepo.findByVaiTroIn(vaiTro, pageable);
		for (NguoiDung nd : pageResult) {
			if (nd.getVaiTro() != null) {
				nd.getVaiTro().size();
			}
		}
		return pageResult;
	}

	@Override
	public List<NguoiDung> getNguoiDungByVaiTro(Set<VaiTro> vaiTro) {
		return nguoiDungRepo.findByVaiTroIn(vaiTro);
	}

	@Override
	public NguoiDung saveUserForAdmin(TaiKhoanDTO dto) {
		NguoiDung nd = new NguoiDung();
		nd.setHoTen(dto.getHoTen());
		nd.setDiaChi(dto.getDiaChi());
		nd.setEmail(dto.getEmail());
		nd.setSoDienThoai(dto.getSdt());
		nd.setPassword(bCryptPasswordEncoder.encode(dto.getPassword()));

		Set<VaiTro> vaiTro  = new HashSet<>();
		VaiTro vt = vaiTroRepo.findByTenVaiTro(dto.getTenVaiTro());
		if (vt != null) {
			vaiTro.add(vt);
		}
		nd.setVaiTro(vaiTro);

		return nguoiDungRepo.save(nd);
	}

	// GHI ĐÈ CHÍNH XÁC: Hàm cập nhật thông tin tài khoản dành cho Admin quản trị
	@Override
	public void updateUserForAdmin(TaiKhoanDTO dto) {
		NguoiDung nd = nguoiDungRepo.findById(dto.getId()).orElse(null);
		if (nd != null) {
			nd.setHoTen(dto.getHoTen());
			nd.setSoDienThoai(dto.getSdt());
			nd.setDiaChi(dto.getDiaChi());

			// Kiểm tra nếu Admin có nhập mật khẩu mới thì tiến hành mã hóa và cập nhật
			if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
				nd.setPassword(bCryptPasswordEncoder.encode(dto.getPassword()));
			}

			// Cập nhật lại phân quyền (Quyền hạn nhóm người dùng)
			if (dto.getTenVaiTro() != null && !dto.getTenVaiTro().isEmpty()) {
				Set<VaiTro> vaiTros = new HashSet<>();
				VaiTro vt = vaiTroRepo.findByTenVaiTro(dto.getTenVaiTro());
				if (vt != null) {
					vaiTros.add(vt);
					nd.setVaiTro(vaiTros);
				}
			}
			nguoiDungRepo.save(nd);
		}
	}

	@Override
	public void deleteById(long id) {
		nguoiDungRepo.deleteById(id);
	}
}
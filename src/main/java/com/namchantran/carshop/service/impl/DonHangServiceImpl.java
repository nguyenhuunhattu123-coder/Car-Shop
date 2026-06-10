package com.namchantran.carshop.service.impl;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.namchantran.carshop.dto.SearchDonHangObject;
import com.namchantran.carshop.entities.DonHang;
import com.namchantran.carshop.entities.NguoiDung;
import com.namchantran.carshop.repository.DonHangRepository;
import com.namchantran.carshop.service.DonHangService;
import com.querydsl.core.BooleanBuilder;

// DÒNG ĐÃ ĐƯỢC BỔ SUNG ĐỂ SỬA LỖI BIÊN DỊCH
import com.namchantran.carshop.entities.QDonHang;

@Service
public class DonHangServiceImpl implements DonHangService {

	// Thay thế Field Injection bằng Constructor Injection chuẩn chỉnh
	private final DonHangRepository donHangRepo;

	@Autowired
	public DonHangServiceImpl(DonHangRepository donHangRepo) {
		this.donHangRepo = donHangRepo;
	}

	// Helper kiểm tra chuỗi an toàn chống NullPointerException
	private boolean hasValue(String s) {
		return s != null && !s.isEmpty();
	}

	@Override
	@org.springframework.transaction.annotation.Transactional
	public Page<DonHang> getAllDonHangByFilter(SearchDonHangObject object, int page) throws ParseException {
		BooleanBuilder builder = new BooleanBuilder();

		String trangThaiDon = object.getTrangThaiDon();
		String tuNgay = object.getTuNgay();
		String denNgay = object.getDenNgay();
		SimpleDateFormat formatDate = new SimpleDateFormat("dd-MM-yyyy");

		if (hasValue(trangThaiDon)) {
			builder.and(QDonHang.donHang.trangThaiDonHang.eq(trangThaiDon));
		}

		if (hasValue(tuNgay)) {
			if (!hasValue(trangThaiDon) || "Đang chờ giao".equals(trangThaiDon) || "Đã hủy".equals(trangThaiDon)) {
				builder.and(QDonHang.donHang.ngayDatHang.goe(formatDate.parse(tuNgay)));
			} else if ("Đang giao".equals(trangThaiDon)) {
				builder.and(QDonHang.donHang.ngayGiaoHang.goe(formatDate.parse(tuNgay)));
			} else { // hoàn thành
				builder.and(QDonHang.donHang.ngayNhanHang.goe(formatDate.parse(tuNgay)));
			}
		}

		if (hasValue(denNgay)) {
			if (!hasValue(trangThaiDon) || "Đang chờ giao".equals(trangThaiDon) || "Đã hủy".equals(trangThaiDon)) {
				builder.and(QDonHang.donHang.ngayDatHang.loe(formatDate.parse(denNgay)));
			} else if ("Đang giao".equals(trangThaiDon)) {
				builder.and(QDonHang.donHang.ngayGiaoHang.loe(formatDate.parse(denNgay)));
			} else { // hoàn thành
				builder.and(QDonHang.donHang.ngayNhanHang.loe(formatDate.parse(denNgay)));
			}
		}

		Page<DonHang> pageResult = donHangRepo.findAll(builder, PageRequest.of(page - 1, 6));
		for (DonHang dh : pageResult) {
			if (dh.getDanhSachChiTiet() != null) {
				dh.getDanhSachChiTiet().size(); // Khởi tạo Lazy collection
			}
			if (dh.getNguoiDat() != null && dh.getNguoiDat().getVaiTro() != null) {
				dh.getNguoiDat().getVaiTro().size();
			}
			if (dh.getShipper() != null && dh.getShipper().getVaiTro() != null) {
				dh.getShipper().getVaiTro().size();
			}
		}
		return pageResult;
	}

	@Override
	public DonHang update(DonHang dh) {
		return donHangRepo.save(dh);
	}

	@Override
	@org.springframework.transaction.annotation.Transactional
	public DonHang findById(long id) {
		DonHang dh = donHangRepo.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));
		if (dh.getDanhSachChiTiet() != null) {
			dh.getDanhSachChiTiet().size();
		}
		if (dh.getNguoiDat() != null && dh.getNguoiDat().getVaiTro() != null) {
			dh.getNguoiDat().getVaiTro().size();
		}
		if (dh.getShipper() != null && dh.getShipper().getVaiTro() != null) {
			dh.getShipper().getVaiTro().size();
		}
		return dh;
	}

	@Override
	public List<DonHang> findByTrangThaiDonHangAndShipper(String trangThai, NguoiDung shipper) {
		return donHangRepo.findByTrangThaiDonHangAndShipper(trangThai, shipper);
	}

	@Override
	public DonHang save(DonHang dh) {
		return donHangRepo.save(dh);
	}

	@Override
	public List<Object> layDonHangTheoThangVaNam() {
		return donHangRepo.layDonHangTheoThangVaNam();
	}

	@Override
	@org.springframework.transaction.annotation.Transactional
	public List<DonHang> getDonHangByNguoiDung(NguoiDung ng) {
		List<DonHang> list = donHangRepo.findByNguoiDat(ng);
		for (DonHang dh : list) {
			if (dh.getDanhSachChiTiet() != null) {
				dh.getDanhSachChiTiet().size(); // Khởi tạo Lazy collection
			}
			if (dh.getNguoiDat() != null && dh.getNguoiDat().getVaiTro() != null) {
				dh.getNguoiDat().getVaiTro().size();
			}
			if (dh.getShipper() != null && dh.getShipper().getVaiTro() != null) {
				dh.getShipper().getVaiTro().size();
			}
		}
		return list;
	}

	@Override
	@org.springframework.transaction.annotation.Transactional
	public Page<DonHang> findDonHangByShipper(SearchDonHangObject object, int page, int size, NguoiDung shipper) throws ParseException {
		BooleanBuilder builder = new BooleanBuilder();

		String trangThaiDon = object.getTrangThaiDon();
		String tuNgay = object.getTuNgay();
		String denNgay = object.getDenNgay();
		SimpleDateFormat formatDate = new SimpleDateFormat("dd-MM-yyyy");

		builder.and(QDonHang.donHang.shipper.eq(shipper));

		if (hasValue(trangThaiDon)) {
			builder.and(QDonHang.donHang.trangThaiDonHang.eq(trangThaiDon));
		}

		if (hasValue(tuNgay)) {
			if ("Đang giao".equals(trangThaiDon)) {
				builder.and(QDonHang.donHang.ngayGiaoHang.goe(formatDate.parse(tuNgay)));
			} else { // hoàn thành
				builder.and(QDonHang.donHang.ngayNhanHang.goe(formatDate.parse(tuNgay)));
			}
		}

		if (hasValue(denNgay)) {
			if ("Đang giao".equals(trangThaiDon)) {
				builder.and(QDonHang.donHang.ngayGiaoHang.loe(formatDate.parse(denNgay)));
			} else { // hoàn thành
				builder.and(QDonHang.donHang.ngayNhanHang.loe(formatDate.parse(denNgay)));
			}
		}

		Page<DonHang> pageResult = donHangRepo.findAll(builder, PageRequest.of(page - 1, size));
		for (DonHang dh : pageResult) {
			if (dh.getDanhSachChiTiet() != null) {
				dh.getDanhSachChiTiet().size(); // Khởi tạo Lazy collection
			}
			if (dh.getNguoiDat() != null && dh.getNguoiDat().getVaiTro() != null) {
				dh.getNguoiDat().getVaiTro().size();
			}
			if (dh.getShipper() != null && dh.getShipper().getVaiTro() != null) {
				dh.getShipper().getVaiTro().size();
			}
		}
		return pageResult;
	}

	@Override
	public int countByTrangThaiDonHang(String trangThaiDonHang) {
		return donHangRepo.countByTrangThaiDonHang(trangThaiDonHang);
	}
}
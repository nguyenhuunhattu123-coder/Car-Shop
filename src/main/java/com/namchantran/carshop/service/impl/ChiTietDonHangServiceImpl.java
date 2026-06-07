package com.namchantran.carshop.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // Bắt buộc import để quản lý Transaction an toàn

import com.namchantran.carshop.entities.ChiTietDonHang;
import com.namchantran.carshop.repository.ChiTietDonHangRepository;
import com.namchantran.carshop.service.ChiTietDonHangService;

@Service
public class ChiTietDonHangServiceImpl implements ChiTietDonHangService {

	@Autowired
	private ChiTietDonHangRepository repo;

	@Override
	@Transactional // FIX LỖI: Đảm bảo nếu lỗi 1 item thì toàn bộ danh sách sẽ rollback, không gây lệch kho/lệch tiền
	public List<ChiTietDonHang> save(List<ChiTietDonHang> list) {
		if (list == null || list.isEmpty()) {
			return list;
		}
		return repo.saveAll(list);
	}

	// BỔ SUNG NGHIỆP VỤ: Lấy danh sách xe thuộc một đơn hàng cụ thể (Phục vụ Admin/Shipper xem chi tiết đơn)
	@Override
	public List<ChiTietDonHang> getChiTietByDonHangId(long donHangId) {
		// Hãy đảm bảo trong ChiTietDonHangRepository đã khai báo hàm: List<ChiTietDonHang> findByDonHangId(long donHangId);
		return repo.findByDonHangId(donHangId);
	}
}
package com.namchantran.carshop.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // Bổ sung để quản lý transaction

import com.namchantran.carshop.entities.ChiMucGioHang;
import com.namchantran.carshop.entities.GioHang;
import com.namchantran.carshop.entities.SanPham;
import com.namchantran.carshop.repository.ChiMucGioHangRepository;
import com.namchantran.carshop.service.ChiMucGioHangService;

@Service
public class ChiMucGioHangServiceImpl implements ChiMucGioHangService {

	@Autowired
	private ChiMucGioHangRepository repo;

	@Override
	public ChiMucGioHang getChiMucGioHangBySanPhamAndGioHang(SanPham sp, GioHang g) {
		// Kiểm tra an toàn trước khi truy vấn dữ liệu dưới Repository
		if (sp == null || g == null) {
			return null;
		}
		return repo.findBySanPhamAndGioHang(sp, g);
	}

	@Override
	@Transactional // Đảm bảo lưu dữ liệu an toàn vào DB
	public ChiMucGioHang saveChiMucGiohang(ChiMucGioHang c) {
		if (c == null) {
			return null;
		}
		return repo.save(c);
	}

	@Override
	@Transactional // FIX LỖI: Bắt buộc có Transaction khi thực hiện lệnh xóa dữ liệu
	public void deleteChiMucGiohang(ChiMucGioHang c) {
		if (c != null) {
			repo.delete(c);
		}
	}

	@Override
	public List<ChiMucGioHang> getChiMucGioHangByGioHang(GioHang g) {
		if (g == null) {
			return java.util.Collections.emptyList(); // Trả về danh sách rỗng thay vì null để tránh lỗi ở Frontend
		}
		return repo.findByGioHang(g);
	}

	@Override
	@Transactional // FIX HIỆU NĂNG: Gom hành động xóa toàn bộ giỏ hàng khi thanh toán vào 1 transaction duy nhất
	public void deleteAllChiMucGiohang(List<ChiMucGioHang> c) {
		if (c != null && !c.isEmpty()) {
			repo.deleteAll(c);
		}
	}
}
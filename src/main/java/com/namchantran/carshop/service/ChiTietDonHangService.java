package com.namchantran.carshop.service;

import java.util.List;

import com.namchantran.carshop.entities.ChiTietDonHang;

public interface ChiTietDonHangService {
	List<ChiTietDonHang> save(List<ChiTietDonHang> list);

    // BỔ SUNG NGHIỆP VỤ: Lấy danh sách xe thuộc một đơn hàng cụ thể (Phục vụ Admin/Shipper xem chi tiết đơn)
    List<ChiTietDonHang> getChiTietByDonHangId(long donHangId);
}

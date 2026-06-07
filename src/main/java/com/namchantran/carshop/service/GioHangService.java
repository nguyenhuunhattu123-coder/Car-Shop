package com.namchantran.carshop.service;

import com.namchantran.carshop.entities.GioHang;
import com.namchantran.carshop.entities.NguoiDung;

public interface GioHangService {
	
	GioHang getGioHangByNguoiDung(NguoiDung n);
	
	GioHang save(GioHang g);
}

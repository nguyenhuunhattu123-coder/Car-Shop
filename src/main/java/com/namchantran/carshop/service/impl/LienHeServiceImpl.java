package com.namchantran.carshop.service.impl;

import java.text.ParseException;
import java.text.SimpleDateFormat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.namchantran.carshop.dto.SearchLienHeObject;
import com.namchantran.carshop.entities.LienHe;
import com.namchantran.carshop.repository.LienHeRepository;
import com.namchantran.carshop.service.LienHeService;
import com.querydsl.core.BooleanBuilder;

// 1. ĐỒNG BỘ HÓA: Thêm import để sửa lỗi "Cannot resolve symbol 'QLienHe'"
import com.namchantran.carshop.entities.QLienHe;

@Service
public class LienHeServiceImpl implements LienHeService {

	// 2. ĐỒNG BỘ HÓA: Thay thế Field Injection bằng Constructor Injection chuẩn chỉnh
	private final LienHeRepository lienHeRepo;

	@Autowired
	public LienHeServiceImpl(LienHeRepository lienHeRepo) {
		this.lienHeRepo = lienHeRepo;
	}

	// 3. ĐỒNG BỘ HÓA: Helper kiểm tra chuỗi an toàn chống NullPointerException giống DonHangServiceImpl
	private boolean hasValue(String s) {
		return s != null && !s.isEmpty();
	}

	@Override
	public Page<LienHe> getLienHeByFilter(SearchLienHeObject object, int page) throws ParseException {
		BooleanBuilder builder = new BooleanBuilder();

		String trangThai = object.getTrangThaiLienHe();
		String tuNgay = object.getTuNgay();
		String denNgay = object.getDenNgay();
		SimpleDateFormat formatDate = new SimpleDateFormat("dd-MM-yyyy");

		// Áp dụng hasValue giúp code ngắn gọn và tường minh hơn
		if (hasValue(trangThai)) {
			builder.and(QLienHe.lienHe.trangThai.eq(trangThai));
		}

		if (hasValue(tuNgay)) {
			builder.and(QLienHe.lienHe.ngayLienHe.goe(formatDate.parse(tuNgay)));
		}

		if (hasValue(denNgay)) {
			builder.and(QLienHe.lienHe.ngayLienHe.loe(formatDate.parse(denNgay)));
		}

		// FIX LỖI PHÂN TRANG: Đảm bảo số trang truyền vào không bị âm nếu Frontend gửi page = 0 hoặc 1
		int pageIndex = page - 1;
		if (pageIndex < 0) {
			pageIndex = 0;
		}

		return lienHeRepo.findAll(builder, PageRequest.of(pageIndex, 2));
	}

	@Override
	public LienHe findById(long id) {
		// FIX LỖI CRASH: Thay vì dùng .get() dễ gây lỗi NoSuchElementException, ta dùng .orElse(null) an toàn
		return lienHeRepo.findById(id).orElse(null);
	}

	@Override
	public LienHe save(LienHe lh) {
		return lienHeRepo.save(lh);
	}

	@Override
	public int countByTrangThai(String trangThai) {
		return lienHeRepo.countByTrangThai(trangThai);
	}
}
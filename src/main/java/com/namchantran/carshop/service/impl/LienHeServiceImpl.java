package com.namchantran.carshop.service.impl;

import java.text.ParseException;
import java.text.SimpleDateFormat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.namchantran.carshop.dto.SearchLienHeObject;
import com.namchantran.carshop.entities.LienHe;
import com.namchantran.carshop.entities.QLienHe; // Giữ lại import để sử dụng bộ lọc nâng cao
import com.namchantran.carshop.repository.LienHeRepository;
import com.namchantran.carshop.service.LienHeService;
import com.querydsl.core.BooleanBuilder;

@Service
public class LienHeServiceImpl implements LienHeService {

	@Autowired
	private LienHeRepository lienHeRepo;

	@Override
	public Page<LienHe> getLienHeByFilter(SearchLienHeObject object, int page) throws ParseException {
		BooleanBuilder builder = new BooleanBuilder();

		// FIX LỖI: Tránh NullPointerException nếu Object truyền từ Frontend bị trống các trường filter
		String trangThai = object.getTrangThaiLienHe() != null ? object.getTrangThaiLienHe() : "";
		String tuNgay = object.getTuNgay();
		String denNgay = object.getDenNgay();
		SimpleDateFormat formatDate = new SimpleDateFormat("dd-MM-yyyy");

		if (!trangThai.equals("")) {
			builder.and(QLienHe.lienHe.trangThai.eq(trangThai));
		}

		// FIX LỖI: Đảo điều kiện check null lên trước để không bị lỗi gãy logic dữ liệu khi trích xuất chuỗi
		if (tuNgay != null && !tuNgay.equals("")) {
			builder.and(QLienHe.lienHe.ngayLienHe.goe(formatDate.parse(tuNgay)));
		}

		if (denNgay != null && !denNgay.equals("")) {
			builder.and(QLienHe.lienHe.ngayLienHe.loe(formatDate.parse(denNgay)));
		}

		// FIX LỖI PHÂN TRANG: Đảm bảo số trang truyền vào không bị âm (nhỏ hơn 0) nếu Frontend gửi page = 0 hoặc 1
		int pageIndex = page - 1;
		if (pageIndex < 0) {
			pageIndex = 0;
		}

		return lienHeRepo.findAll(builder, PageRequest.of(pageIndex, 2));
	}

	@Override
	public LienHe findById(long id) {
		// FIX LỖI CRASH: Thay vì dùng .get() trực tiếp dễ gây lỗi NoSuchElementException, ta dùng .orElse(null) an toàn hơn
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
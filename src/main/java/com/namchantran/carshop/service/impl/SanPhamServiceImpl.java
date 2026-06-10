package com.namchantran.carshop.service.impl;

import java.util.List;
import java.util.Set;

import javax.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;

import com.namchantran.carshop.dto.SanPhamDto;
import com.namchantran.carshop.dto.SearchSanPhamObject;
import com.namchantran.carshop.entities.SanPham;
import com.namchantran.carshop.entities.QSanPham; // FIX: Giải quyết triệt để lỗi Cannot resolve symbol
import com.namchantran.carshop.repository.DanhMucRepository;
import com.namchantran.carshop.repository.HangSanXuatRepository;
import com.namchantran.carshop.repository.SanPhamRepository;
import com.namchantran.carshop.service.SanPhamService;
import com.querydsl.core.BooleanBuilder;

@Service
@Transactional
public class SanPhamServiceImpl implements SanPhamService {

	private static final Logger log = LoggerFactory.getLogger(SanPhamServiceImpl.class);


	private final SanPhamRepository sanPhamRepo;
	private final DanhMucRepository danhMucRepo;
	private final HangSanXuatRepository hangSanXuatRepo;

	@Autowired
	public SanPhamServiceImpl(SanPhamRepository sanPhamRepo,
	                          DanhMucRepository danhMucRepo,
	                          HangSanXuatRepository hangSanXuatRepo) {
		this.sanPhamRepo = sanPhamRepo;
		this.danhMucRepo = danhMucRepo;
		this.hangSanXuatRepo = hangSanXuatRepo;
	}

	// ----------------------------------------------------------------
	// Helpers: Các hàm hỗ trợ tối ưu và tái sử dụng mã nguồn
	// ----------------------------------------------------------------
	private boolean hasValue(String s) {
		return s != null && !s.isEmpty();
	}

	private void applyPriceFilter(BooleanBuilder builder, String price) {
		if (!hasValue(price)) return;
		switch (price) {
			case "duoi-200-trieu":
				builder.and(QSanPham.sanPham.donGia.lt(200_000_000L));
				break;
			case "200-trieu-den-400-trieu":
				builder.and(QSanPham.sanPham.donGia.between(200_000_000L, 400_000_000L));
				break;
			case "400-trieu-den-600-trieu":
				builder.and(QSanPham.sanPham.donGia.between(400_000_000L, 600_000_000L));
				break;
			case "600-trieu-den-900-trieu":
				builder.and(QSanPham.sanPham.donGia.between(600_000_000L, 900_000_000L));
				break;
			case "tren-900-trieu":
				builder.and(QSanPham.sanPham.donGia.gt(900_000_000L));
				break;
			default:
				break;
		}
	}

	// FIX: Giải quyết lỗi trùng lặp mã nguồn (Duplicated code fragment) và Redundant length check
	private void applyKeywordFilter(BooleanBuilder builder, String[] keywords) {
		if (keywords != null) {
			for (String kw : keywords) {
				if (hasValue(kw)) {
					builder.and(QSanPham.sanPham.tenSanPham.like("%" + kw + "%"));
				}
			}
		}
	}

	// ----------------------------------------------------------------
	// Nghiệp vụ chuyển đổi và lưu trữ xử lý dữ liệu
	// ----------------------------------------------------------------
	public SanPham convertFromSanPhamDto(SanPhamDto dto) {
		SanPham sanPham = new SanPham();
		if (hasValue(dto.getId())) {
			sanPham.setId(Long.parseLong(dto.getId()));
		}
		sanPham.setTenSanPham(dto.getTenSanPham());
		sanPham.setHopSo(dto.getHopSo());
		sanPham.setDanhMuc(danhMucRepo.findById(dto.getDanhMucId())
				.orElseThrow(() -> new RuntimeException("Danh mục không tồn tại: " + dto.getDanhMucId())));
		sanPham.setHangSanXuat(hangSanXuatRepo.findById(dto.getNhaSXId())
				.orElseThrow(() -> new RuntimeException("Hãng sản xuất không tồn tại: " + dto.getNhaSXId())));
		sanPham.setDonGia(Long.parseLong(dto.getDonGia()));
		sanPham.setMauXe(dto.getMauXe());
		sanPham.setThongTinBaoHanh(dto.getThongTinBaoHanh());
		sanPham.setThongTinChung(dto.getThongTinChung());
		sanPham.setXuatSu(dto.getXuatSu());
		sanPham.setSoKM(dto.getSoKM());
		sanPham.setSoChoNgoi(dto.getSoChoNgoi());
		sanPham.setDonViKho(Integer.parseInt(dto.getDonViKho()));
		sanPham.setKieuDang(dto.getKieuDang());
		return sanPham;
	}

	@Override
	public SanPham save(SanPhamDto dto) {
		SanPham sp = convertFromSanPhamDto(dto);
		log.debug("Lưu sản phẩm mới: {}", sp);
		return sanPhamRepo.save(sp);
	}

	@Override
	public SanPham update(SanPhamDto dto) {
		return sanPhamRepo.save(convertFromSanPhamDto(dto));
	}

	@Override
	public void deleteById(long id) {
		sanPhamRepo.deleteById(id);
	}

	@Override
	public SanPham getSanPhamById(long id) {
		return sanPhamRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại: " + id));
	}

	@Override
	public Page<SanPham> getAllSanPhamByFilter(SearchSanPhamObject object, int page, int limit) {
		BooleanBuilder builder = new BooleanBuilder();

		Sort sort = Sort.by(Direction.ASC, "donGia");
		if ("desc".equals(object.getSapXepTheoGia())) {
			sort = Sort.by(Direction.DESC, "donGia");
		}

		// FIX: Thay thế equals("") bằng helper hasValue() tối ưu gọn gàng
		if (hasValue(object.getDanhMucId())) {
			builder.and(QSanPham.sanPham.danhMuc
					.eq(danhMucRepo.findById(Long.parseLong(object.getDanhMucId())).orElse(null)));
		}

		if (hasValue(object.getHangSXId())) {
			builder.and(QSanPham.sanPham.hangSanXuat
					.eq(hangSanXuatRepo.findById(Long.parseLong(object.getHangSXId())).orElse(null)));
		}

		applyPriceFilter(builder, object.getDonGia());

		return sanPhamRepo.findAll(builder, PageRequest.of(page, limit, sort));
	}

	@Override
	public List<SanPham> getLatestSanPham() {
		return sanPhamRepo.findFirst12ByDanhMucTenDanhMucContainingIgnoreCaseOrderByIdDesc("Ô tô");
	}

	public Iterable<SanPham> getSanPhamByTenSanPhamWithoutPaginate(SearchSanPhamObject object) {
		BooleanBuilder builder = new BooleanBuilder();

		applyKeywordFilter(builder, object.getKeyword());
		applyPriceFilter(builder, object.getDonGia());

		return sanPhamRepo.findAll(builder);
	}

	@Override
	public Page<SanPham> getSanPhamByTenSanPham(SearchSanPhamObject object, int page, int resultPerPage) {
		BooleanBuilder builder = new BooleanBuilder();
		String sort = object.getSort();
		String brand = object.getBrand();
		String manufactor = object.getManufactor();

		applyKeywordFilter(builder, object.getKeyword());
		applyPriceFilter(builder, object.getDonGia());

		if (hasValue(brand)) {
			builder.and(QSanPham.sanPham.danhMuc.tenDanhMuc.eq(brand));
		}
		if (hasValue(manufactor)) {
			builder.and(QSanPham.sanPham.hangSanXuat.tenHangSanXuat.eq(manufactor));
		}

		if ("newest".equals(sort)) {
			return sanPhamRepo.findAll(builder, PageRequest.of(page - 1, resultPerPage, Direction.DESC, "id"));
		} else if ("priceAsc".equals(sort)) {
			return sanPhamRepo.findAll(builder, PageRequest.of(page - 1, resultPerPage, Direction.ASC, "donGia"));
		} else if ("priceDes".equals(sort)) {
			return sanPhamRepo.findAll(builder, PageRequest.of(page - 1, resultPerPage, Direction.DESC, "donGia"));
		}
		return sanPhamRepo.findAll(builder, PageRequest.of(page - 1, resultPerPage));
	}

	public List<SanPham> getAllSanPhamByList(Set<Long> idList) {
		return sanPhamRepo.findByIdIn(idList);
	}

	@Override
	public Page<SanPham> getSanPhamByTenSanPhamForAdmin(String tenSanPham, int page, int size) {
		BooleanBuilder builder = new BooleanBuilder();
		if (hasValue(tenSanPham)) {
			builder.and(QSanPham.sanPham.tenSanPham.like("%" + tenSanPham + "%"));
		}
		return sanPhamRepo.findAll(builder, PageRequest.of(page, size));
	}

	@Override
	public Iterable<SanPham> getSanPhamByTenDanhMuc(String brand) {
		BooleanBuilder builder = new BooleanBuilder();
		if (hasValue(brand)) {
			builder.and(QSanPham.sanPham.danhMuc.tenDanhMuc.eq(brand));
		}
		return sanPhamRepo.findAll(builder);
	}

	@Override
	public Page<SanPham> getSanPhamByBrand(SearchSanPhamObject object, int page, int resultPerPage) {
		BooleanBuilder builder = new BooleanBuilder();
		String brand = object.getBrand();
		String manufactor = object.getManufactor();
		String kieuDang = object.getKieuDang();
		String soKM = object.getSoKM();
		String soChoNgoi = object.getSoChoNgoi();

		applyPriceFilter(builder, object.getDonGia());

		if (hasValue(brand)) {
			builder.and(QSanPham.sanPham.danhMuc.tenDanhMuc.eq(brand));
		}
		if (hasValue(manufactor)) {
			builder.and(QSanPham.sanPham.hangSanXuat.tenHangSanXuat.eq(manufactor));
		}
		if (hasValue(kieuDang)) {
			builder.and(QSanPham.sanPham.kieuDang.like("%" + kieuDang + "%"));
		}
		if (hasValue(soKM)) {
			builder.and(QSanPham.sanPham.soKM.like("%" + soKM + "%"));
		}
		if (hasValue(soChoNgoi)) {
			builder.and(QSanPham.sanPham.soChoNgoi.eq(soChoNgoi));
		}

		return sanPhamRepo.findAll(builder, PageRequest.of(page - 1, resultPerPage));
	}
}
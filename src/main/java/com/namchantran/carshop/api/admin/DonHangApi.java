package com.namchantran.carshop.api.admin;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.namchantran.carshop.dto.SearchDonHangObject;
import com.namchantran.carshop.entities.ChiTietDonHang;
import com.namchantran.carshop.entities.DonHang;
import com.namchantran.carshop.entities.SanPham;
import com.namchantran.carshop.service.DonHangService;
import com.namchantran.carshop.service.NguoiDungService;

@RestController
@RequestMapping("/api/don-hang")
public class DonHangApi {

	@Autowired
	private DonHangService donHangService;

	@Autowired
	private NguoiDungService nguoiDungService;

	// Lấy danh sách đơn hàng theo bộ lọc tìm kiếm (Phân trang)
	@GetMapping("/all")
	public Page<DonHang> getDonHangByFilter(
			@RequestParam(defaultValue = "1") int page,
			@RequestParam String trangThai,
			@RequestParam String tuNgay,
			@RequestParam String denNgay) throws ParseException {

		SearchDonHangObject object = new SearchDonHangObject();
		object.setDenNgay(denNgay);
		object.setTrangThaiDon(trangThai);
		object.setTuNgay(tuNgay);

		// DonHangServiceImpl đã xử lý page - 1 nên ở đây chỉ cần truyền page
		return donHangService.getAllDonHangByFilter(object, page);
	}

	// Lấy thông tin một đơn hàng cụ thể theo ID
	@GetMapping("/{id}")
	public DonHang getDonHangById(@PathVariable long id) {
		return donHangService.findById(id);
	}

	// Phân công đơn hàng cho Shipper vận chuyển
	@PostMapping("/assign")
	public void phanCongDonHang(@RequestParam("shipper") String emailShipper,
	                            @RequestParam("donHangId") long donHangId) {
		DonHang dh = donHangService.findById(donHangId);
		dh.setTrangThaiDonHang("Đang giao");
		dh.setShipper(nguoiDungService.findByEmail(emailShipper));

		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		try {
			String dateStr = format.format(new Date());
			Date date = format.parse(dateStr);
			dh.setNgayGiaoHang(date);
		} catch (ParseException e) {
			e.printStackTrace();
		}

		donHangService.save(dh);
	}

	// Xác nhận hoàn thành đơn hàng - Tự động cộng/trừ số lượng kho bãi, cập nhật chi tiết đơn hàng
	@PostMapping("/update")
	public void xacNhanHoanThanhDon(@RequestParam("donHangId") long donHangId,
	                                @RequestParam("ghiChu") String ghiChuAdmin) {
		DonHang dh = donHangService.findById(donHangId);

		// ĐÃ ĐỔI THÀNH: getListChiTietDonHang() để khớp chính xác cấu trúc Entity đã sửa lỗi Lazy
		if (dh.getDanhSachChiTiet() != null) {
			for(ChiTietDonHang ct : dh.getDanhSachChiTiet()) {
				SanPham sp = ct.getSanPham();
				if (sp != null) {
					// Đồng bộ số lượng xe đã bán và cập nhật kho bãi thực tế
					sp.setDonViBan(sp.getDonViBan() + ct.getSoLuongNhanHang());
					sp.setDonViKho(sp.getDonViKho() - ct.getSoLuongNhanHang());
				}
			}
		}

		dh.setTrangThaiDonHang("Hoàn thành");

		// Chống lỗi gán chuỗi Null Pointer Exception nếu ghi chú trống
		String ghiChu = (dh.getGhiChu() != null) ? dh.getGhiChu() : "";
		if (ghiChuAdmin != null && !ghiChuAdmin.trim().equals("")) {
			if (!ghiChu.equals("")) {
				ghiChu += "<br> Ghi chú admin:\n" + ghiChuAdmin;
			} else {
				ghiChu = "Ghi chú admin:\n" + ghiChuAdmin;
			}
		}
		dh.setGhiChu(ghiChu);
		donHangService.save(dh);
	}

	// Hủy đơn hàng từ góc độ quản trị viên
	@PostMapping("/cancel")
	public void huyDonHangAdmin(@RequestParam("donHangId") long donHangId) {
		DonHang dh = donHangService.findById(donHangId);
		dh.setTrangThaiDonHang("Đã bị hủy");
		donHangService.save(dh);
	}

	// Lấy dữ liệu thống kê doanh số theo tháng/năm để làm biểu đồ báo cáo
	@GetMapping("/report")
	public List<Object> test() {
		return donHangService.layDonHangTheoThangVaNam();
	}
}
package com.namchantran.carshop.controller;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.SessionAttributes;

import com.namchantran.carshop.dto.ListCongViecDTO;
import com.namchantran.carshop.entities.NguoiDung;
import com.namchantran.carshop.entities.VaiTro;
import com.namchantran.carshop.service.DanhMucService;
import com.namchantran.carshop.service.DonHangService;
import com.namchantran.carshop.service.HangSanXuatService;
import com.namchantran.carshop.service.LienHeService;
import com.namchantran.carshop.service.NguoiDungService;
import com.namchantran.carshop.service.VaiTroService;

@Controller
@RequestMapping("/admin")
@SessionAttributes("loggedInUser")
public class AdminController {

	@Autowired
	private DanhMucService danhMucService;

	@Autowired
	private HangSanXuatService hangSXService;

	@Autowired
	private NguoiDungService nguoiDungService;

	@Autowired
	private VaiTroService vaiTroService;

	@Autowired
	private LienHeService lienHeService;

	@Autowired
	private DonHangService donHangService;

	// Đổ thông tin User đang đăng nhập vào Session của View
	@ModelAttribute("loggedInUser")
	public NguoiDung loggedInUser() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
			return nguoiDungService.findByEmail(auth.getName());
		}
		return null;
	}

	// Trang chủ Dashboard quản trị
	@GetMapping
	public String adminPage(Model model) {
		ListCongViecDTO listCongViec = new ListCongViecDTO();
		listCongViec.setSoDonHangMoi(donHangService.countByTrangThaiDonHang("Đang chờ giao"));
		listCongViec.setSoDonhangChoDuyet(donHangService.countByTrangThaiDonHang("Chờ duyệt"));
		listCongViec.setSoLienHeMoi(lienHeService.countByTrangThai("Đang chờ trả lời"));

		model.addAttribute("listCongViec", listCongViec);
		return "admin/trangAdmin";
	}

	@GetMapping("/danh-muc")
	public String quanLyDanhMucPage() {
		return "admin/quanLyDanhMuc";
	}

	@GetMapping("/nhan-hieu")
	public String quanLyNhanHieuPage() {
		return "admin/quanLyNhanHieu";
	}

	@GetMapping("/lien-he")
	public String quanLyLienHePage() {
		return "admin/quanLyLienHe";
	}

	@GetMapping("/san-pham")
	public String quanLySanPhamPage(Model model) {
		model.addAttribute("listNhanHieu", hangSXService.getALlHangSX());
		model.addAttribute("listDanhMuc", danhMucService.getAllDanhMuc());
		return "admin/quanLySanPham";
	}

	@GetMapping("/profile")
	public String profilePage(Model model, HttpServletRequest request) {
		NguoiDung user = getSessionUser(request);
		if (user == null) {
			return "redirect:/login"; // Đẩy về login nếu session hết hạn
		}
		model.addAttribute("user", user);
		return "admin/profile";
	}

	@PostMapping("/profile/update")
	public String updateNguoiDung(@ModelAttribute NguoiDung nd, HttpServletRequest request) {
		NguoiDung currentUser = getSessionUser(request);
		if (currentUser != null) {
			currentUser.setDiaChi(nd.getDiaChi());
			currentUser.setHoTen(nd.getHoTen());
			currentUser.setSoDienThoai(nd.getSoDienThoai());
			nguoiDungService.updateUser(currentUser);
		}
		return "redirect:/admin/profile";
	}

	// Trang quản lý đơn hàng & Phân bổ danh sách phân việc cho Shipper
	@GetMapping("/don-hang")
	public String quanLyDonHangPage(Model model) {
		Set<VaiTro> vaiTro = new HashSet<>();
		VaiTro roleShipper = vaiTroService.findByTenVaiTro("ROLE_SHIPPER");

		if (roleShipper != null) {
			vaiTro.add(roleShipper);
		}

		// Gọi hàm nạp toàn bộ danh sách Shipper không phân trang từ NguoiDungService
		List<NguoiDung> shippers = nguoiDungService.getNguoiDungByVaiTro(vaiTro);

		if (shippers != null) {
			for (NguoiDung shipper : shippers) {
				shipper.setListDonHang(donHangService.findByTrangThaiDonHangAndShipper("Đang giao", shipper));
			}
		}

		model.addAttribute("allShipper", shippers);
		return "admin/quanLyDonHang";
	}

	@GetMapping("/tai-khoan")
	public String quanLyTaiKhoanPage(Model model) {
		model.addAttribute("listVaiTro", vaiTroService.findAllVaiTro());
		return "admin/quanLyTaiKhoan";
	}

	@GetMapping("/thong-ke")
	public String thongKePage(Model model) {
		return "admin/thongKe";
	}

	// Hàm an toàn trích xuất thông tin User từ HTTP Session
	public NguoiDung getSessionUser(HttpServletRequest request) {
		if (request.getSession() != null) {
			return (NguoiDung) request.getSession().getAttribute("loggedInUser");
		}
		return null;
	}
}
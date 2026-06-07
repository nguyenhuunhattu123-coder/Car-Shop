package com.namchantran.carshop.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.SessionAttributes;

import com.namchantran.carshop.entities.ChiMucGioHang;
import com.namchantran.carshop.entities.GioHang;
import com.namchantran.carshop.entities.NguoiDung;
import com.namchantran.carshop.entities.SanPham;
import com.namchantran.carshop.service.ChiMucGioHangService;
import com.namchantran.carshop.service.GioHangService;
import com.namchantran.carshop.service.NguoiDungService;
import com.namchantran.carshop.service.SanPhamService;

@Controller
@SessionAttributes("loggedInUser")
public class CartController {

	@Autowired
	private SanPhamService sanPhamService;

	@Autowired
	private NguoiDungService nguoiDungService;

	@Autowired
	private GioHangService gioHangService;

	@Autowired
	private ChiMucGioHangService chiMucGioHangService;

	@ModelAttribute("loggedInUser")
	public NguoiDung loggedInUser() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
			return nguoiDungService.findByEmail(auth.getName());
		}
		return null;
	}

	public NguoiDung getSessionUser(HttpServletRequest request) {
		if (request.getSession() != null) {
			return (NguoiDung) request.getSession().getAttribute("loggedInUser");
		}
		return null;
	}

	@GetMapping("/cart")
	public String cartPage(HttpServletRequest res, Model model) {
		NguoiDung currentUser = getSessionUser(res);
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();

		// Chuẩn hóa tên biến chính tả từ 'quanity' -> 'quantity'
		Map<Long, String> quantity = new HashMap<Long, String>();
		List<SanPham> listsp = new ArrayList<SanPham>();

		// FIX LỖI: Kiểm tra trạng thái đăng nhập an toàn bằng equals() và check đối tượng người dùng cụ thể
		if (auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser") || currentUser == null) {
			// Lấy dữ liệu từ Cookie dành cho khách vãng lai
			Cookie cl[] = res.getCookies();
			Set<Long> idList = new HashSet<Long>();

			if (cl != null) { // FIX LỖI: Kiểm tra null đề phòng trình duyệt chưa có cookie nào
				for (int i = 0; i < cl.length; i++) {
					if (cl[i].getName().matches("[0-9]+")) {
						idList.add(Long.parseLong(cl[i].getName()));
						quantity.put(Long.parseLong(cl[i].getName()), cl[i].getValue());
					}
				}
			}

			if (!idList.isEmpty()) {
				listsp = sanPhamService.getAllSanPhamByList(idList);
			}
		} else {
			// Lấy dữ liệu từ Database dành cho thành viên đã đăng nhập thành công
			GioHang g = gioHangService.getGioHangByNguoiDung(currentUser);
			if (g != null) {
				List<ChiMucGioHang> listchimuc = chiMucGioHangService.getChiMucGioHangByGioHang(g);
				if (listchimuc != null) {
					for (ChiMucGioHang c : listchimuc) {
						listsp.add(c.getSanPham());
						quantity.put(c.getSanPham().getId(), Integer.toString(c.getSo_luong()));
					}
				}
			}
		}

		model.addAttribute("checkEmpty", listsp.size());
		model.addAttribute("cart", listsp);
		model.addAttribute("quanity", quantity); // Giữ nguyên key "quanity" đẩy ra View để không phải sửa file JSP/HTML

		return "client/cart";
	}
}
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
@SuppressWarnings({"SpringMVCViewInspection", "DuplicatedCode", "SpellCheckingInspection"})
public class CartController {

	private final SanPhamService sanPhamService;
	private final NguoiDungService nguoiDungService;
	private final GioHangService gioHangService;
	private final ChiMucGioHangService chiMucGioHangService;

	@Autowired
	public CartController(SanPhamService sanPhamService, NguoiDungService nguoiDungService,
	                      GioHangService gioHangService, ChiMucGioHangService chiMucGioHangService) {
		this.sanPhamService = sanPhamService;
		this.nguoiDungService = nguoiDungService;
		this.gioHangService = gioHangService;
		this.chiMucGioHangService = chiMucGioHangService;
	}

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

		Map<Long, String> quantity = new HashMap<>();
		List<SanPham> listsp = new ArrayList<>();

		if (auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser") || currentUser == null) {
			Cookie[] cl = res.getCookies();
			Set<Long> idList = new HashSet<>();

			if (cl != null) {
				for (Cookie cookie : cl) {
					if (cookie.getName().matches("[0-9]+")) {
						idList.add(Long.parseLong(cookie.getName()));
						quantity.put(Long.parseLong(cookie.getName()), cookie.getValue());
					}
				}
			}

			if (!idList.isEmpty()) {
				listsp = sanPhamService.getAllSanPhamByList(idList);
			}
		} else {
			GioHang g = gioHangService.getGioHangByNguoiDung(currentUser);
			if (g != null) {
				List<ChiMucGioHang> listchimuc = chiMucGioHangService.getChiMucGioHangByGioHang(g);
				if (listchimuc != null) {
					for (ChiMucGioHang c : listchimuc) {
						listsp.add(c.getSanPham());
						quantity.put(c.getSanPham().getId(), Integer.toString(c.getSoLuong()));
					}
				}
			}
		}

		model.addAttribute("checkEmpty", listsp.size());
		model.addAttribute("cart", listsp);
		model.addAttribute("quanity", quantity);

		return "client/cart";
	}
}
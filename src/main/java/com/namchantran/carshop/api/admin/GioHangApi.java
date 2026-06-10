package com.namchantran.carshop.api.admin;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttributes;

import com.namchantran.carshop.entities.ChiMucGioHang;
import com.namchantran.carshop.entities.GioHang;
import com.namchantran.carshop.entities.NguoiDung;
import com.namchantran.carshop.entities.ResponseObject;
import com.namchantran.carshop.entities.SanPham;
import com.namchantran.carshop.service.ChiMucGioHangService;
import com.namchantran.carshop.service.GioHangService;
import com.namchantran.carshop.service.NguoiDungService;
import com.namchantran.carshop.service.SanPhamService;

@RestController
@RequestMapping("api/gio-hang")
@SessionAttributes("loggedInUser")
@SuppressWarnings({"DuplicatedCode", "SpellCheckingInspection", "unused"})
public class GioHangApi {

	private final NguoiDungService nguoiDungService;
	private final GioHangService gioHangService;
	private final SanPhamService sanPhamService;
	private final ChiMucGioHangService chiMucGioHangService;

	@Autowired
	public GioHangApi(NguoiDungService nguoiDungService, GioHangService gioHangService,
	                  SanPhamService sanPhamService, ChiMucGioHangService chiMucGioHangService) {
		this.nguoiDungService = nguoiDungService;
		this.gioHangService = gioHangService;
		this.sanPhamService = sanPhamService;
		this.chiMucGioHangService = chiMucGioHangService;
	}

	@ModelAttribute("loggedInUser")
	public NguoiDung loggedInUser() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().toString().equals("anonymousUser")) {
			return nguoiDungService.findByEmail(auth.getName());
		}
		return null;
	}

	public NguoiDung getSessionUser(HttpServletRequest request) {
		NguoiDung user = (NguoiDung) request.getSession().getAttribute("loggedInUser");
		if (user == null) {
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().toString().equals("anonymousUser")) {
				user = nguoiDungService.findByEmail(auth.getName());
				request.getSession().setAttribute("loggedInUser", user);
			}
		}
		return user;
	}

	@GetMapping("/addSanPham")
	public ResponseObject addToCart(@RequestParam String id, HttpServletRequest request, HttpServletResponse response) {
		ResponseObject ro = new ResponseObject();
		SanPham sp = sanPhamService.getSanPhamById(Long.parseLong(id));

		if (sp == null || sp.getDonViKho() == 0) {
			ro.setStatus("false");
			return ro;
		}

		NguoiDung currentUser = getSessionUser(request);
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();

		if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().toString().equals("anonymousUser")) {
			Cookie[] clientCookies = request.getCookies();
			boolean found = false;

			if (clientCookies != null) {
				for (Cookie cookie : clientCookies) {
					if (cookie.getName().equals(id)) {
						cookie.setValue(Integer.toString(Integer.parseInt(cookie.getValue()) + 1));
						cookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
						cookie.setMaxAge(60 * 60 * 24 * 7);
						response.addCookie(cookie);
						found = true;
						break;
					}
				}
			}

			if (!found) {
				Cookie c = new Cookie(id, "1");
				c.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
				c.setMaxAge(60 * 60 * 24 * 7);
				response.addCookie(c);
			}
		} else {
			if (currentUser == null) {
				ro.setStatus("false");
				return ro;
			}

			GioHang g = gioHangService.getGioHangByNguoiDung(currentUser);
			if (g == null) {
				g = new GioHang();
				g.setNguoiDung(currentUser);
				g = gioHangService.save(g);
			}

			ChiMucGioHang c = chiMucGioHangService.getChiMucGioHangBySanPhamAndGioHang(sp, g);
			if (c == null) {
				c = new ChiMucGioHang();
				c.setGioHang(g);
				c.setSanPham(sp);
				c.setSoLuong(1);
			} else {
				c.setSoLuong(c.getSoLuong() + 1);
			}
			chiMucGioHangService.saveChiMucGiohang(c);
		}
		ro.setStatus("success");
		return ro;
	}

	@GetMapping("/changSanPhamQuanity")
	public ResponseObject changeQuanity(@RequestParam String id, @RequestParam String value, HttpServletRequest request, HttpServletResponse response) {
		NguoiDung currentUser = getSessionUser(request);
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		ResponseObject ro = new ResponseObject();

		if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().toString().equals("anonymousUser")) {
			Cookie[] clientCookies = request.getCookies();
			if (clientCookies != null) {
				for (Cookie cookie : clientCookies) {
					if (cookie.getName().equals(id)) {
						cookie.setValue(value);
						cookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
						cookie.setMaxAge(60 * 60 * 24 * 7);
						response.addCookie(cookie);
						break;
					}
				}
			}
		} else {
			GioHang g = gioHangService.getGioHangByNguoiDung(currentUser);
			SanPham sp = sanPhamService.getSanPhamById(Long.parseLong(id));
			ChiMucGioHang c = chiMucGioHangService.getChiMucGioHangBySanPhamAndGioHang(sp, g);
			if (c != null) {
				c.setSoLuong(Integer.parseInt(value));
				chiMucGioHangService.saveChiMucGiohang(c);
			}
		}
		ro.setStatus("success");
		return ro;
	}

	@GetMapping("/deleteFromCart")
	public ResponseObject deleteSanPham(@RequestParam String id, HttpServletRequest request, HttpServletResponse response) {
		NguoiDung currentUser = getSessionUser(request);
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		ResponseObject ro = new ResponseObject();

		if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().toString().equals("anonymousUser")) {
			Cookie[] clientCookies = request.getCookies();
			if (clientCookies != null) {
				for (Cookie cookie : clientCookies) {
					if (cookie.getName().equals(id)) {
						cookie.setMaxAge(0);
						cookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
						response.addCookie(cookie);
						break;
					}
				}
			}
		} else {
			GioHang g = gioHangService.getGioHangByNguoiDung(currentUser);
			SanPham sp = sanPhamService.getSanPhamById(Long.parseLong(id));
			ChiMucGioHang c = chiMucGioHangService.getChiMucGioHangBySanPhamAndGioHang(sp, g);
			if (c != null) {
				chiMucGioHangService.deleteChiMucGiohang(c);
			}
		}

		ro.setStatus("success");
		return ro;
	}
}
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
public class GioHangApi {

	@Autowired
	private NguoiDungService nguoiDungService;
	@Autowired
	private GioHangService gioHangService;
	@Autowired
	private SanPhamService sanPhamService;
	@Autowired
	private ChiMucGioHangService chiMucGioHangService;

	@ModelAttribute("loggedInUser")
	public NguoiDung loggedInUser() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().toString().equals("anonymousUser")) {
			return nguoiDungService.findByEmail(auth.getName());
		}
		return null;
	}

	// Sửa hàm lấy user an toàn để chống lỗi NullPointerException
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

		// Sửa logic so sánh chuỗi anonymousUser chuẩn Java
		if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().toString().equals("anonymousUser")) {
			// Sử dụng cookie để lưu đối với khách vãng lai
			Cookie clientCookies[] = request.getCookies();
			boolean found = false;

			if (clientCookies != null) {
				for (int i = 0; i < clientCookies.length; i++) {
					if (clientCookies[i].getName().equals(id)) {
						clientCookies[i].setValue(Integer.toString(Integer.parseInt(clientCookies[i].getValue()) + 1));
						clientCookies[i].setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath()); // Sửa lỗi path động
						clientCookies[i].setMaxAge(60 * 60 * 24 * 7);
						response.addCookie(clientCookies[i]);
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
			// Sử dụng database để lưu đối với thành viên đã đăng nhập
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
				c.setSo_luong(1);
			} else {
				c.setSo_luong(c.getSo_luong() + 1);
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
			Cookie clientCookies[] = request.getCookies();
			if (clientCookies != null) {
				for (int i = 0; i < clientCookies.length; i++) {
					if (clientCookies[i].getName().equals(id)) {
						clientCookies[i].setValue(value);
						clientCookies[i].setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
						clientCookies[i].setMaxAge(60 * 60 * 24 * 7);
						response.addCookie(clientCookies[i]);
						break;
					}
				}
			}
		} else {
			GioHang g = gioHangService.getGioHangByNguoiDung(currentUser);
			SanPham sp = sanPhamService.getSanPhamById(Long.parseLong(id));
			ChiMucGioHang c = chiMucGioHangService.getChiMucGioHangBySanPhamAndGioHang(sp, g);
			if (c != null) {
				c.setSo_luong(Integer.parseInt(value));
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
			Cookie clientCookies[] = request.getCookies();
			if (clientCookies != null) {
				for (int i = 0; i < clientCookies.length; i++) {
					if (clientCookies[i].getName().equals(id)) {
						clientCookies[i].setMaxAge(0); // Xóa cookie
						clientCookies[i].setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
						response.addCookie(clientCookies[i]);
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
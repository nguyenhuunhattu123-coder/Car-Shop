package com.namchantran.carshop.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttributes;

import com.namchantran.carshop.dto.SearchSanPhamObject;
import com.namchantran.carshop.entities.DanhMuc;
import com.namchantran.carshop.entities.LienHe;
import com.namchantran.carshop.entities.NguoiDung;
import com.namchantran.carshop.entities.ResponseObject;
import com.namchantran.carshop.entities.SanPham;
import com.namchantran.carshop.service.DanhMucService;
import com.namchantran.carshop.service.LienHeService;
import com.namchantran.carshop.service.NguoiDungService;
import com.namchantran.carshop.service.SanPhamService;

@Controller
@SessionAttributes("loggedInUser")
// Đã xóa @RequestMapping("/") ở đây để tránh lỗi cấu hình đường dẫn
public class ClientController {

	@Autowired
	private SanPhamService sanPhamService;

	@Autowired
	private NguoiDungService nguoiDungService;

	@Autowired
	private DanhMucService danhMucService;

	@Autowired
	private LienHeService lienHeService;

	@ModelAttribute("loggedInUser")
	public NguoiDung loggedInUser() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
			return nguoiDungService.findByEmail(auth.getName());
		}
		return null;
	}

	@ModelAttribute("listDanhMuc")
	public List<DanhMuc> listDanhMuc(){
		return danhMucService.getAllDanhMuc();
	}

	public NguoiDung getSessionUser(HttpServletRequest request) {
		return (NguoiDung) request.getSession().getAttribute("loggedInUser");
	}

	// Đã thêm "/" vào đây để chỉ định rõ đây là trang chủ
	@GetMapping("/")
	public String clientPage(Model model) {
		return "client/home";
	}

	@GetMapping("/login")
	public String loginPage() {
		return "client/login";
	}

	@GetMapping("/contact")
	public String contactPage() {
		return "client/contact";
	}

	@PostMapping("/createContact")
	@ResponseBody
	public ResponseObject createContact(@RequestBody LienHe lh)
	{
		lh.setNgayLienHe(new Date());
		lienHeService.save(lh);
		return new ResponseObject();
	}

	@GetMapping("/store")
	public String storePage(@RequestParam(defaultValue = "1") int page,
	                        @RequestParam(defaultValue = "") String range,
	                        @RequestParam(defaultValue = "") String brand,
	                        @RequestParam(defaultValue = "") String manufactor,
	                        @RequestParam(defaultValue = "") String kieuDang,
	                        @RequestParam(defaultValue = "") String soKM,
	                        @RequestParam(defaultValue = "") String soChoNgoi,
	                        Model model) {
		SearchSanPhamObject obj = new SearchSanPhamObject();
		obj.setBrand(brand);
		obj.setDonGia(range);
		obj.setManufactor(manufactor);
		obj.setKieuDang(kieuDang);

		obj.setSoKM(soKM);
		obj.setSoChoNgoi(soChoNgoi);

		// FIX LỖI Ở ĐÂY: Sử dụng (page - 1) vì Spring Data JPA tính trang đầu tiên là trang số 0
		Page<SanPham> list = sanPhamService.getSanPhamByBrand(obj, page - 1, 12);

		int totalPage = list.getTotalPages();
		model.addAttribute("totalPage", totalPage);
		model.addAttribute("list", list.getContent());
		model.addAttribute("currentPage", page);
		model.addAttribute("range", range);
		model.addAttribute("brand", brand);
		model.addAttribute("manufactor", manufactor);
		model.addAttribute("kieuDang", kieuDang);
		model.addAttribute("soKM", soKM);
		model.addAttribute("soChoNgoi", soChoNgoi);

		List<Integer> pagelist = new ArrayList<Integer>();

		//Lap ra danh sach cac trang
		if(page==1 || page ==2 || page == 3 || page == 4)
		{
			for(int i = 2; i <=5 && i<=totalPage; i++)
			{
				pagelist.add(i);
			}
		}else if(page == totalPage)
		{
			for(int i = totalPage; i >= totalPage - 3 && i> 1; i--)
			{
				pagelist.add(i);
			}
			Collections.sort(pagelist);
		}else
		{
			for(int i = page; i <= page + 2 && i<= totalPage; i++)
			{
				pagelist.add(i);
			}
			for(int i = page-1; i >= page - 2 && i> 1; i--)
			{
				pagelist.add(i);
			}
			Collections.sort(pagelist);
		}
		model.addAttribute("pageList",pagelist);

		//Lay cac danh muc va hang san xuat tim thay
		Set<String> hangsx = new HashSet<String>();
		Set<String> pinSet = new HashSet<String>();
		Iterable<SanPham> dum = sanPhamService.getSanPhamByTenDanhMuc(brand);
		for(SanPham sp: dum)
		{
			if (sp.getHangSanXuat() != null) {
				hangsx.add(sp.getHangSanXuat().getTenHangSanXuat());
			}
			if(brand.equals("Ô Tô") && sp.getSoChoNgoi() != null)
			{
				pinSet.add(sp.getSoChoNgoi());
			}
		}
		model.addAttribute("hangsx",hangsx);
		model.addAttribute("pinSet",pinSet);
		return "client/store";
	}

	@GetMapping("/sp")
	public String detailspPage(@RequestParam int id, Model model) {
		SanPham sp = sanPhamService.getSanPhamById(id);
		model.addAttribute("sp", sp);
		return "client/detailsp";
	}

	@GetMapping(value = "/logout")
	public String logoutPage(HttpServletRequest request, HttpServletResponse response, HttpSession session) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null) {
			new SecurityContextLogoutHandler().logout(request, response, auth);
		}
		return "redirect:/login?logout";
	}

	@GetMapping("/shipping")
	public String shippingPage(Model model) {
		return "client/shipping";
	}

	@GetMapping("/guarantee")
	public String guaranteePage(Model model) {
		return "client/guarantee";
	}

}
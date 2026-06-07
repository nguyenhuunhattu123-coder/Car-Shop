package com.namchantran.carshop.api.admin;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import com.namchantran.carshop.entities.DanhMuc;
import com.namchantran.carshop.entities.ResponseObject;
import com.namchantran.carshop.service.DanhMucService;

@RestController
@RequestMapping("api/danh-muc")
public class DanhMucApi {

	@Autowired
	private DanhMucService danhMucService;

	@GetMapping("/all")
	public Page<DanhMuc> getAllDanhMuc(@RequestParam(defaultValue = "1") int page) {
		return danhMucService.getAllDanhMucForPageable(page-1, 6);
	}

	@GetMapping("/allForReal")
	public List<DanhMuc> getRealAllDanhMuc() {
		return danhMucService.getAllDanhMuc();
	}

	@GetMapping("/{id}")
	public DanhMuc getDanhMucById(@PathVariable long id) {
		return danhMucService.getDanhMucById(id);
	}

	@PostMapping(value = "/save")
	public ResponseObject addDanhMuc(@RequestBody @Valid DanhMuc newDanhMuc, BindingResult result, HttpServletRequest request) {
		ResponseObject ro = new ResponseObject();

		if (result.hasErrors()) {
			Map<String, String> errors = result.getFieldErrors().stream()
					.collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));
			ro.setErrorMessages(errors);
			ro.setStatus("fail");
		} else {
			danhMucService.save(newDanhMuc);
			// CẬP NHẬT LẠI SESSION NGAY KHI THÊM MỚI THÀNH CÔNG
			request.getSession().setAttribute("listDanhMuc", danhMucService.getAllDanhMuc());

			ro.setData(newDanhMuc);
			ro.setStatus("success");
		}
		return ro;
	}

	@PutMapping(value = "/update")
	public ResponseObject updateDanhMuc(@RequestBody @Valid DanhMuc editDanhMuc, BindingResult result, HttpServletRequest request) {
		ResponseObject ro = new ResponseObject();

		if (result.hasErrors()) {
			Map<String, String> errors = result.getFieldErrors().stream()
					.collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));
			ro.setErrorMessages(errors);
			ro.setStatus("fail");
		} else {
			danhMucService.update(editDanhMuc);
			// CẬP NHẬT LẠI SESSION NGAY KHI CẬP NHẬT THÀNH CÔNG
			request.getSession().setAttribute("listDanhMuc", danhMucService.getAllDanhMuc());

			ro.setData(editDanhMuc);
			ro.setStatus("success");
		}
		return ro;
	}

	@DeleteMapping("/delete/{id}")
	public String deleteDanhMuc(@PathVariable long id, HttpServletRequest request) {
		danhMucService.deleteById(id);
		// CẬP NHẬT LẠI SESSION KHI XÓA THÀNH CÔNG
		request.getSession().setAttribute("listDanhMuc", danhMucService.getAllDanhMuc());
		return "OK !";
	}
}
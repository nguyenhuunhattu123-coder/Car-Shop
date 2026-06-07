package com.namchantran.carshop.service;

import java.util.List;

import com.namchantran.carshop.entities.VaiTro;

public interface VaiTroService {

	VaiTro findByTenVaiTro(String tenVaiTro);
	List<VaiTro> findAllVaiTro();
}

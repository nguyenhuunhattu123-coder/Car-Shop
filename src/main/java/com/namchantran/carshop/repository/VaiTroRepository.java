package com.namchantran.carshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.namchantran.carshop.entities.VaiTro;

public interface VaiTroRepository extends JpaRepository<VaiTro, Long> {

	VaiTro findByTenVaiTro(String tenVaiTro);
}

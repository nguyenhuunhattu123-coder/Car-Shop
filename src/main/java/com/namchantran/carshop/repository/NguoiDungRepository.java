package com.namchantran.carshop.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.namchantran.carshop.entities.NguoiDung;
import com.namchantran.carshop.entities.VaiTro;

public interface NguoiDungRepository extends JpaRepository<NguoiDung, Long>{

	NguoiDung findByEmail(String email);

	// ĐÃ THÊM CHỮ "In" VÀO CUỐI TÊN HÀM
	Page<NguoiDung> findByVaiTroIn(Set<VaiTro> vaiTro, Pageable of);

	// ĐÃ THÊM CHỮ "In" VÀO CUỐI TÊN HÀM
	List<NguoiDung> findByVaiTroIn(Set<VaiTro> vaiTro);
}
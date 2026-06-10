package com.namchantran.carshop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import com.namchantran.carshop.entities.DonHang;
import com.namchantran.carshop.entities.NguoiDung;

public interface DonHangRepository extends JpaRepository<DonHang, Long>, QuerydslPredicateExecutor<DonHang> {

	// FIX: Loại bỏ từ khóa 'public' dư thừa
	List<DonHang> findByTrangThaiDonHangAndShipper(String trangThai, NguoiDung shipper);

	// FIX: Thêm lệnh chặn kiểm tra cú pháp sai của IntelliJ đối với alias function trong JPQL
	//noinspection JpaQlInspection
	@Query(value = "select DATE_FORMAT(dh.ngayNhanHang, '%m') as month, "
			+ " DATE_FORMAT(dh.ngayNhanHang, '%Y') as year, sum((ct.donGia / ct.soLuongDat) * ct.soLuongNhanHang) as total "
			+ " from DonHang dh, ChiTietDonHang ct"
			+ " where dh.id = ct.donHang.id and dh.trangThaiDonHang ='Hoàn thành'"
			+ " group by DATE_FORMAT(dh.ngayNhanHang, '%Y'), DATE_FORMAT(dh.ngayNhanHang, '%m')"
			+ " order by year asc" )
	List<Object> layDonHangTheoThangVaNam();

	// FIX: Loại bỏ từ khóa 'public' dư thừa
	List<DonHang> findByNguoiDat(NguoiDung ng);

	// FIX: Loại bỏ từ khóa 'public' dư thừa
	int countByTrangThaiDonHang(String trangThaiDonHang);

}
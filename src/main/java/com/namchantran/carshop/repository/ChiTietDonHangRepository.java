package com.namchantran.carshop.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.namchantran.carshop.entities.ChiTietDonHang;

public interface ChiTietDonHangRepository extends JpaRepository<ChiTietDonHang, Long> {

    // Thêm dòng này để Spring tự động sinh câu lệnh SQL SELECT * WHERE don_hang_id = ?
    List<ChiTietDonHang> findByDonHangId(long donHangId);
}
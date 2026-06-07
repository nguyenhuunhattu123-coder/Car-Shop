package com.namchantran.carshop.config;

import java.util.HashSet;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import com.namchantran.carshop.entities.NguoiDung;
import com.namchantran.carshop.entities.VaiTro;
import com.namchantran.carshop.repository.NguoiDungRepository;
import com.namchantran.carshop.repository.VaiTroRepository;

@Component
public class DataSeeder implements ApplicationListener<ContextRefreshedEvent> {

	// Cờ chống chạy lại khi context refresh nhiều lần
	private boolean alreadySetup = false;

	@Autowired
	private NguoiDungRepository userRepository;

	@Autowired
	private VaiTroRepository roleRepository;

	@Autowired
	private BCryptPasswordEncoder passwordEncoder;

	@Override
	public void onApplicationEvent(ContextRefreshedEvent event) {
		if (alreadySetup) return;
		alreadySetup = true;

		// Khởi tạo vai trò
		ensureRole("ROLE_ADMIN");
		ensureRole("ROLE_MEMBER");
		ensureRole("ROLE_SHIPPER");

		// Tài khoản Admin mặc định
		if (userRepository.findByEmail("admin@gmail.com") == null) {
			NguoiDung admin = new NguoiDung();
			admin.setEmail("admin@gmail.com");
			admin.setPassword(passwordEncoder.encode("123456"));
			admin.setHoTen("Nguyễn Văn Hiếu");
			admin.setSoDienThoai("123456789");
			HashSet<VaiTro> roles = new HashSet<>();
			roles.add(roleRepository.findByTenVaiTro("ROLE_ADMIN"));
			roles.add(roleRepository.findByTenVaiTro("ROLE_MEMBER"));
			admin.setVaiTro(roles);
			userRepository.save(admin);
		}

		// Tài khoản Member mặc định
		if (userRepository.findByEmail("member@gmail.com") == null) {
			NguoiDung member = new NguoiDung();
			member.setEmail("member@gmail.com");
			member.setPassword(passwordEncoder.encode("123456"));
			HashSet<VaiTro> roles = new HashSet<>();
			roles.add(roleRepository.findByTenVaiTro("ROLE_MEMBER"));
			member.setVaiTro(roles);
			userRepository.save(member);
		}

		// Tài khoản Shipper mặc định
		if (userRepository.findByEmail("shipper@gmail.com") == null) {
			NguoiDung shipper = new NguoiDung();
			shipper.setEmail("shipper@gmail.com");
			shipper.setPassword(passwordEncoder.encode("123456"));
			HashSet<VaiTro> roles = new HashSet<>();
			roles.add(roleRepository.findByTenVaiTro("ROLE_SHIPPER"));
			shipper.setVaiTro(roles);
			userRepository.save(shipper);
		}
	}

	/** Tạo vai trò nếu chưa tồn tại */
	private void ensureRole(String tenVaiTro) {
		if (roleRepository.findByTenVaiTro(tenVaiTro) == null) {
			roleRepository.save(new VaiTro(tenVaiTro));
		}
	}
}

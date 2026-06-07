package com.namchantran.carshop.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.BeanIds;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

	@Autowired
	private AuthenticationSuccessHandler successHandler;

	@Autowired
	@Lazy // Phá vỡ vòng lặp phụ thuộc (Circular Dependency)
	private UserDetailsService userDetailsService;

	@Bean
	public BCryptPasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// 1. FIX LỖI: NoSuchBeanDefinitionException (Cho phép Inject AuthenticationManager)
	@Bean(name = BeanIds.AUTHENTICATION_MANAGER)
	@Override
	public AuthenticationManager authenticationManagerBean() throws Exception {
		return super.authenticationManagerBean();
	}

	@Override
	protected void configure(AuthenticationManagerBuilder auth) throws Exception {
		auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
	}

	@Override
	protected void configure(HttpSecurity http) throws Exception {
		http.csrf().disable()
				.authorizeRequests()

				// 2. FIX LỖI: Cấp quyền truy cập tự do vào các thư mục tĩnh, trang xem sản phẩm và API
				// ĐÃ BỔ SUNG "/api/**"
				.antMatchers("/", "/register", "/login", "/store", "/sp", "/api/**",
						"/resources/**", "/Frontend/**", "/css/**", "/js/**", "/images/**", "/img/**").permitAll()

				// Yêu cầu quyền ADMIN cho các trang quản trị
				.antMatchers("/admin/**").hasRole("ADMIN")

				// Các trang còn lại yêu cầu phải đăng nhập
				.anyRequest().authenticated()
				.and()
				.formLogin()
				.loginPage("/login")
				.successHandler(successHandler)
				.permitAll()
				.and()
				.logout()
				.permitAll();
	}
}
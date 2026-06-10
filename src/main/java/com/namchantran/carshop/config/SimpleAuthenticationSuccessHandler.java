package com.namchantran.carshop.config;

import java.io.IOException;
import java.util.Collection;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
public class SimpleAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

	private RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException, ServletException {

		Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

		boolean isAdmin = false;
		boolean isShipper = false;
		boolean isMember = false;

		for (GrantedAuthority authority : authorities) {
			if (authority.getAuthority().contains("ROLE_ADMIN")) {
				isAdmin = true;
				break;
			} else if (authority.getAuthority().equals("ROLE_SHIPPER")) {
				isShipper = true;
			} else if (authority.getAuthority().equals("ROLE_MEMBER")) {
				isMember = true;
			}
		}

		try {
			if (isAdmin) {
				redirectStrategy.sendRedirect(request, response, "/admin");
			} else if (isShipper) {
				redirectStrategy.sendRedirect(request, response, "/shipper");
			} else if (isMember) {
				redirectStrategy.sendRedirect(request, response, "/");
			} else {
				throw new IllegalStateException();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

}

package com.fashionstore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.authorizeHttpRequests(auth -> auth
				.requestMatchers("/", "/login", "/register", "/register/**", "/forgot-password", "/forgot-password/**", "/search", "/category/**", "/product/**", "/favicon.ico", "/favicon.png", "/payment/vnpay/return",
						"/payment/vnpay/ipn", "/css/**", "/js/**", "/images/**", "/uploads/**", "/error")
				.permitAll()
				.requestMatchers("/admin/orders/**", "/admin/imports/**", "/admin/inventory/**",
						"/admin/attributes/**", "/admin/packing/**", "/admin/handover/**")
				.hasAnyRole("ADMIN", "STAFF")
				.requestMatchers("/admin/reviews/**", "/admin/users/**", "/admin/statistics/**").hasRole("ADMIN")
				.requestMatchers("/admin/**").hasRole("ADMIN")
				.anyRequest().authenticated())
				.formLogin(form -> form.loginPage("/login").loginProcessingUrl("/login").usernameParameter("email")
						.passwordParameter("password").defaultSuccessUrl("/", true).failureUrl("/login?error")
						.permitAll())
				.logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout").permitAll());
		return http.build();
	}
}

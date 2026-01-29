package com.leenhouse.backend1.config;

import com.leenhouse.backend1.security.JwtFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // 1. Tài nguyên tĩnh và Auth
                        .requestMatchers("/uploads/**").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()

                        // 2. Phân quyền Categories & Products
                        .requestMatchers(HttpMethod.GET, "/api/categories/**", "/api/products/**").permitAll()
                        .requestMatchers("/api/categories/**", "/api/products/**").hasAuthority("ROLE_ADMIN")

                        // 3. Phân quyền Giỏ hàng (Dùng matchers rộng hơn cho chắc chắn)
                        .requestMatchers("/api/cart/**").hasAnyAuthority("ROLE_CLIENT", "ROLE_ADMIN")
                        .requestMatchers("/api/cart").hasAnyAuthority("ROLE_CLIENT", "ROLE_ADMIN")

                        // 🌟 4. PHÂN QUYỀN NOTIFICATIONS (Thêm dòng này để hết lỗi 403)
                        .requestMatchers("/api/notifications/**").hasAnyAuthority("ROLE_CLIENT", "ROLE_ADMIN")

                        // 5. PHÂN QUYỀN ORDERS
                        .requestMatchers(HttpMethod.POST, "/api/orders/**").hasAnyAuthority("ROLE_CLIENT", "ROLE_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/orders/me").hasAnyAuthority("ROLE_CLIENT", "ROLE_ADMIN")

                        // Các link cụ thể của đơn hàng
                        .requestMatchers(HttpMethod.GET, "/api/orders/{id}")
                        .hasAnyAuthority("ROLE_CLIENT", "ROLE_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/orders/{id}/cancel")
                        .hasAnyAuthority("ROLE_CLIENT", "ROLE_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/orders/{id}/update-info")
                        .hasAnyAuthority("ROLE_CLIENT", "ROLE_ADMIN")

                        // Tất cả các hành động Admin (xác nhận, thanh toán, list all...)
                        .requestMatchers("/api/orders/**").hasAuthority("ROLE_ADMIN")

                        // Cấu hình chung
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "X-Requested-With", "Origin"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
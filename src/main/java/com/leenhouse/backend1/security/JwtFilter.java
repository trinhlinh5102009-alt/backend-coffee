package com.leenhouse.backend1.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j // Để log lỗi nếu Token sai
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // 1. Lấy header Authorization
        String header = request.getHeader("Authorization");

        // 2. Kiểm tra nếu có Token Bearer
        if (header != null && header.startsWith("Bearer ")) {
            try {
                String token = header.substring(7);

                // Kiểm tra Token hợp lệ (Tùy thuộc vào JwtUtil của bạn có hàm validate không)
                if (jwtUtil.getEmail(token) != null) {
                    String email = jwtUtil.getEmail(token);
                    String role = jwtUtil.getRole(token);

                    // Đảm bảo Role luôn có tiền tố ROLE_ để khớp với SecurityConfig
                    String finalRole = role.startsWith("ROLE_") ? role : "ROLE_" + role;

                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            List.of(new SimpleGrantedAuthority(finalRole)));

                    // Lưu thông tin xác thực vào hệ thống
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (Exception e) {
                // Nếu Token hết hạn hoặc sai, xóa context để đảm bảo an toàn
                log.error("Lỗi xác thực JWT: {}", e.getMessage());
                SecurityContextHolder.clearContext();
            }
        }

        // 3. Quan trọng: Luôn cho request đi tiếp.
        // Quyền truy cập sẽ do file SecurityConfig quyết định dựa trên Authentication
        // đã set ở trên.
        filterChain.doFilter(request, response);
    }
}
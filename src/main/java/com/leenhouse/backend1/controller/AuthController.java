package com.leenhouse.backend1.controller;

import com.leenhouse.backend1.dto.LoginRequest;
import com.leenhouse.backend1.dto.LoginResponse;
import com.leenhouse.backend1.dto.RegisterRequest;
import com.leenhouse.backend1.dto.ResetPasswordRequest;
import com.leenhouse.backend1.dto.VerifyOtpRequest;
import com.leenhouse.backend1.service.AuthService;
import com.leenhouse.backend1.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin("*")
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    /* ================= ĐĂNG NHẬP ================= */
    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest req) {
        try {
            LoginResponse response = authService.login(req);

            var user = authService.findByEmail(req.getEmail())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

            String token = jwtUtil.generateToken(user);
            response.setToken(token);

            return response;
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, e.getMessage());
        }
    }

    /* ================= ĐĂNG KÝ ================= */
    @PostMapping("/register")
    public void register(@RequestBody RegisterRequest req) {
        try {
            authService.register(req);
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /* ================= QUÊN MẬT KHẨU (GỬI MAIL OTP) ================= */
    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.OK)
    public void forgotPassword(@RequestBody Map<String, String> req) {
        String email = req.get("email");
        if (email == null || email.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nàng chưa nhập email kìa!");
        }

        try {
            authService.forgotPassword(email);
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @PostMapping("/verify-otp")
    @ResponseStatus(HttpStatus.OK)
    public void verifyOtp(@RequestBody VerifyOtpRequest req) {
        if (req.getEmail() == null || req.getOtp() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thiếu email hoặc OTP");
        }

        try {
            authService.verifyOtp(req.getEmail(), req.getOtp());
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.OK)
    public void resetPassword(@RequestBody ResetPasswordRequest req) {
        if (req.getEmail() == null || req.getNewPassword() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Thiếu email hoặc mật khẩu mới");
        }

        authService.resetPassword(req.getEmail(), req.getNewPassword());
    }
}
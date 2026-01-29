package com.leenhouse.backend1.service;

import com.leenhouse.backend1.dto.LoginRequest;
import com.leenhouse.backend1.dto.LoginResponse;
import com.leenhouse.backend1.dto.RegisterRequest;
import com.leenhouse.backend1.entity.User;
import java.util.Optional;

public interface AuthService {
    LoginResponse login(LoginRequest request);

    User createUser(String email, String rawPassword, User.Role role);

    LoginResponse register(RegisterRequest request);

    Optional<User> findByEmail(String email);

    void forgotPassword(String email);

    void verifyOtp(String email, String otp);

    void resetPassword(String email, String newPassword);

}
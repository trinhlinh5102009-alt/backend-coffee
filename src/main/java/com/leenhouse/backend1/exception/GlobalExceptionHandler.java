package com.leenhouse.backend1.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> handleResponseStatusException(ResponseStatusException e) {
        Map<String, String> error = new HashMap<>();

        // Nếu là lỗi 401 (Chưa đăng nhập/Token hết hạn) thì mới báo lỗi đăng nhập
        if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
            error.put("message", "Phiên đăng nhập hết hạn, nàng đăng nhập lại nhé!");
        }
        // Các lỗi khác (404, 400...) thì hiện đúng cái "Reason" mà mình viết trong
        // Service
        else {
            error.put("message", e.getReason() != null ? e.getReason() : "Có lỗi xảy ra");
        }

        return ResponseEntity.status(e.getStatusCode()).body(error);
    }

    // Giữ nguyên cái này cho màn hình Login thực sự
    @ExceptionHandler(org.springframework.security.authentication.BadCredentialsException.class)
    public ResponseEntity<?> handleBadCredentials(
            org.springframework.security.authentication.BadCredentialsException e) {
        Map<String, String> error = new HashMap<>();
        error.put("message", "Email hoặc mật khẩu không đúng rồi nàng ơi!");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    // Để debug lỗi 500 (Cực kỳ quan trọng lúc này)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneralException(Exception e) {
        Map<String, String> error = new HashMap<>();
        // Trong lúc đang code, nàng nên để e.getMessage() để biết lỗi gì nhé
        error.put("message", "Lỗi hệ thống: " + e.getMessage());
        e.printStackTrace(); // In ra console IntelliJ để nàng xem
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
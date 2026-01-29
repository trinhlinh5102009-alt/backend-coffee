package com.leenhouse.backend1.controller;

import com.leenhouse.backend1.entity.Coupon;
import com.leenhouse.backend1.repository.CouponRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponRepository couponRepository;

    @GetMapping("/active")
    public ResponseEntity<List<Coupon>> getActiveCoupons() {
        List<Coupon> activeCoupons = couponRepository.findAll().stream()
                .filter(c -> c.isActive() && c.getExpiryDate().isAfter(LocalDateTime.now()))
                .toList(); // Java 16+; nếu Java 11 dùng .collect(Collectors.toList())
        return ResponseEntity.ok(activeCoupons);
    }
}

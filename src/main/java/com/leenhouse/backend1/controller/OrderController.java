package com.leenhouse.backend1.controller;

import com.leenhouse.backend1.dto.OrderRequest;
import com.leenhouse.backend1.dto.OrderResponse;
import com.leenhouse.backend1.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin("*")
public class OrderController {

    private final OrderService orderService;

    // --- CLIENT ---
    @PostMapping
    public OrderResponse create(@RequestBody OrderRequest request, Authentication authentication) {
        return orderService.create(request, authentication.getName());
    }

    @GetMapping("/me")
    public List<OrderResponse> myOrders(Authentication authentication) {
        return orderService.getMyOrders(authentication.getName());
    }

    // ✨ Sửa lỗi 500: Thêm hàm lấy chi tiết đơn cho khách
    @GetMapping("/{id}")
    public OrderResponse getById(@PathVariable Long id) {
        return orderService.getById(id);
    }

    // ✨ Mở quyền cho khách tự hủy (Bỏ @PreAuthorize Admin)
    @PutMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable Long id, Authentication authentication) {
        // Truyền thêm email để Service kiểm tra xem khách có phải chủ đơn không
        return orderService.cancel(id, authentication.getName());
    }

    // --- ADMIN ---
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping
    public List<OrderResponse> getAll() {
        return orderService.getAll();
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}/pay")
    public OrderResponse pay(@PathVariable Long id) {
        return orderService.pay(id);
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}/confirm")
    public OrderResponse confirm(@PathVariable Long id) {
        return orderService.confirm(id);
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}/preparing")
    public OrderResponse preparing(@PathVariable Long id) {
        return orderService.preparing(id);
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}/done")
    public OrderResponse done(@PathVariable Long id) {
        return orderService.done(id);
    }
}
package com.leenhouse.backend1.controller;

import com.leenhouse.backend1.entity.Order;
import com.leenhouse.backend1.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final OrderRepository orderRepository;

    @PostMapping("/qr")
    public ResponseEntity<?> createVietQr(@RequestParam Long orderId) {

        // 1. Lấy order
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // 2. Lấy số tiền
        double amount = order.getTotalPrice();

        // 3. Thông tin tài khoản nhận tiền (fix cứng cho đồ án)
        String bankCode = "TPB";
        String accountNo = "07585623501"; // STK của bạn
        String accountName = "TRINH PHUONG LINH"; // Tên chủ TK
        String addInfo = "DON_HANG_" + order.getId();

        // 4. Tạo link QR VietQR
        String qrUrl = String.format(
                "https://img.vietqr.io/image/%s-%s-qr_only.png?amount=%.0f&addInfo=%s&accountName=%s",
                bankCode,
                accountNo,
                amount,
                addInfo,
                accountName);

        // 5. Trả về frontend
        return ResponseEntity.ok(Map.of(
                "qrUrl", qrUrl,
                "amount", amount,
                "orderId", order.getId()));
    }
}

package com.leenhouse.backend1.service.impl;

import com.leenhouse.backend1.entity.Notification;
import com.leenhouse.backend1.entity.User;
import com.leenhouse.backend1.repository.NotificationRepository;
import com.leenhouse.backend1.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    public void createOrderNotification(User user, Long orderId, String status) {
        String title = "Cập nhật đơn hàng #" + orderId;
        String body = switch (status) {
            case "CONFIRMED" -> "Quán đã xác nhận đơn hàng của bạn rồi nhé! ✨";
            case "PREPARING" -> "Món quà của bạn đang được pha chế tỉ mỉ đây. ☕";
            case "DONE" -> "Shipper đang mang niềm vui đến cho bạn, chuẩn bị nhận máy nhé! 🛵";
            case "CANCELLED" -> "Đơn hàng đã bị hủy. Đừng buồn, hẹn gặp bạn lần tới nha! 🌸";
            default -> "Đơn hàng của bạn có thay đổi trạng thái.";
        };

        saveNotify(user, title, body, "ORDER");
    }

    @Override
    public void createSystemNotification(User user, String title, String body) {
        saveNotify(user, title, body, "SYSTEM");
    }

    @Override
    public void createPromoNotification(User user, String title, String body) {
        saveNotify(user, title, body, "PROMO");
    }

    private void saveNotify(User user, String title, String body, String type) {
        Notification notify = Notification.builder()
                .user(user)
                .title(title)
                .body(body)
                .type(type)
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build();
        notificationRepository.save(notify);
    }
}
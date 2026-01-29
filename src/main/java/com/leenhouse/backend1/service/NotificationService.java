package com.leenhouse.backend1.service;

import com.leenhouse.backend1.entity.User;

public interface NotificationService {
    void createOrderNotification(User user, Long orderId, String status);

    void createSystemNotification(User user, String title, String body);

    void createPromoNotification(User user, String title, String body);
}
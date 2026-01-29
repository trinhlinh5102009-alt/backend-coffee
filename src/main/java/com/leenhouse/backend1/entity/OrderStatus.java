package com.leenhouse.backend1.entity;

import lombok.Getter;

@Getter
public enum OrderStatus {
    PENDING("Đang chờ"),
    CONFIRMED("Đã xác nhận"),
    PREPARING("Đang pha chế"),
    DONE("Hoàn thành"),
    PAID("Đã thanh toán"),
    CANCELLED("Đã hủy");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }
}
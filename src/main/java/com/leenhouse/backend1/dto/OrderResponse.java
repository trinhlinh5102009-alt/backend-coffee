package com.leenhouse.backend1.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponse {
    private Long id;
    private String fullName;
    private String status;
    private double totalPrice;
    private double shippingFee;
    private String address;
    private String phoneNumber;
    private String note;
    private String paymentMethod;
    private LocalDateTime createdAt;
    private List<OrderItemResponse> items;
    private String paymentQr;
    private String paymentContent;

}
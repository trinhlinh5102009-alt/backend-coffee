package com.leenhouse.backend1.dto;

import lombok.Data;
import java.util.List;

@Data
public class OrderRequest {
    private List<OrderItemRequest> items;
    private String address;
    private String phoneNumber;
    private String note;

    private String couponCode;
    private String paymentMethod;
    private double shippingFee;
}
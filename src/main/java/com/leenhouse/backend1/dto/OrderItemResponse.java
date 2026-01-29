package com.leenhouse.backend1.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderItemResponse {
    private String productName;
    private double price;
    private int quantity;
    private String size;
}
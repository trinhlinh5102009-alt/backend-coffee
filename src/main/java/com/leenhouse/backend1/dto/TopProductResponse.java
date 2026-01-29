package com.leenhouse.backend1.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TopProductResponse {

    private String productName;
    private long totalQuantity;
    private double totalRevenue;
}

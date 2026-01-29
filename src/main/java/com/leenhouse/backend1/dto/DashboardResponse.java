package com.leenhouse.backend1.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class DashboardResponse {

    private double totalRevenue; // Tổng doanh thu
    private long totalOrders; // Tổng đơn
    private Map<String, Long> orderStatus; // PENDING, PAID, DONE...
}

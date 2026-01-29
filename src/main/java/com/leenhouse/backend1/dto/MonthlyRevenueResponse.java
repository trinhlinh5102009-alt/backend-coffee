package com.leenhouse.backend1.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MonthlyRevenueResponse {
    private int year;
    private int month;
    private double revenue;
}

package com.leenhouse.backend1.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class DailyRevenueResponse {

    private LocalDateTime date;
    private Double revenue;
}

package com.leenhouse.backend1.service;

import com.leenhouse.backend1.dto.DailyRevenueResponse;
import com.leenhouse.backend1.dto.DashboardResponse;
import com.leenhouse.backend1.dto.MonthlyRevenueResponse;
import com.leenhouse.backend1.dto.TopProductResponse;

import java.util.List;

public interface DashboardService {

    DashboardResponse overview();

    List<TopProductResponse> topProducts();

    List<DailyRevenueResponse> revenueByDay();

    List<MonthlyRevenueResponse> revenueByMonth();
}

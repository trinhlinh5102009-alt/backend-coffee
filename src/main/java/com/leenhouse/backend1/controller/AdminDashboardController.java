package com.leenhouse.backend1.controller;

import com.leenhouse.backend1.dto.DailyRevenueResponse;
import com.leenhouse.backend1.dto.DashboardResponse;
import com.leenhouse.backend1.dto.MonthlyRevenueResponse;
import com.leenhouse.backend1.dto.TopProductResponse;
import com.leenhouse.backend1.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@CrossOrigin("*")
public class AdminDashboardController {

    private final DashboardService dashboardService;

    // 📊 Tổng quan
    @GetMapping("/overview")
    public DashboardResponse overview() {
        return dashboardService.overview();
    }

    // 🔥 Top sản phẩm
    @GetMapping("/top-products")
    public List<TopProductResponse> topProducts() {
        return dashboardService.topProducts();
    }

    // 🔹 Doanh thu theo ngày
    @GetMapping("/revenue/day")
    public List<DailyRevenueResponse> revenueByDay() {
        return dashboardService.revenueByDay();
    }

    // 🔹 Doanh thu theo tháng
    @GetMapping("/revenue/month")
    public List<MonthlyRevenueResponse> revenueByMonth() {
        return dashboardService.revenueByMonth();
    }
}

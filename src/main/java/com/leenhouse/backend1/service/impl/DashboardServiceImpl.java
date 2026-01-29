package com.leenhouse.backend1.service.impl;

import com.leenhouse.backend1.dto.DailyRevenueResponse;
import com.leenhouse.backend1.dto.DashboardResponse;
import com.leenhouse.backend1.dto.MonthlyRevenueResponse;
import com.leenhouse.backend1.dto.TopProductResponse;
import com.leenhouse.backend1.entity.OrderStatus;
import com.leenhouse.backend1.repository.OrderItemRepository;
import com.leenhouse.backend1.repository.OrderRepository;
import com.leenhouse.backend1.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    @Override
    public DashboardResponse overview() {

        Map<String, Long> statusMap = new HashMap<>();

        for (OrderStatus status : OrderStatus.values()) {
            statusMap.put(
                    status.name(),
                    orderRepository.countByStatus(status));
        }

        return DashboardResponse.builder()
                .totalOrders(orderRepository.count())
                .totalRevenue(orderRepository.totalRevenue())
                .orderStatus(statusMap)
                .build();
    }

    @Override
    public List<TopProductResponse> topProducts() {
        return orderItemRepository.topProducts();
    }

    @Override
    public List<DailyRevenueResponse> revenueByDay() {
        return orderRepository.revenueByDay()
                .stream()
                .map(r -> new DailyRevenueResponse(
                        r.getDate().toLocalDate().atStartOfDay(),
                        r.getRevenue()))
                .toList();
    }

    @Override
    public List<MonthlyRevenueResponse> revenueByMonth() {
        return orderRepository.revenueByMonth();
    }
}

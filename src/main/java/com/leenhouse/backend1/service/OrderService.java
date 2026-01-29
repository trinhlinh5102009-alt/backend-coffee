package com.leenhouse.backend1.service;

import com.leenhouse.backend1.dto.OrderRequest;
import com.leenhouse.backend1.dto.OrderResponse;

import java.util.List;

public interface OrderService {

    // CLIENT
    OrderResponse create(OrderRequest request, String email);

    List<OrderResponse> getMyOrders(String email);

    OrderResponse getById(Long id);

    OrderResponse cancel(Long orderId, String email);

    // ADMIN
    List<OrderResponse> getAll();

    OrderResponse confirm(Long orderId);

    OrderResponse preparing(Long orderId);

    OrderResponse done(Long orderId);

    OrderResponse pay(Long orderId);
}

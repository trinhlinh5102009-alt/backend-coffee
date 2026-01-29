package com.leenhouse.backend1.repository;

import com.leenhouse.backend1.dto.TopProductResponse;
import com.leenhouse.backend1.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("""
                SELECT new com.leenhouse.backend1.dto.TopProductResponse(
                    p.name,
                    CAST(SUM(i.quantity) AS long),
                    SUM(i.price)
                )
                FROM OrderItem i
                JOIN i.product p
                GROUP BY p.name
                ORDER BY SUM(i.quantity) DESC
            """)
    List<TopProductResponse> topProducts();
}
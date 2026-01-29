package com.leenhouse.backend1.repository;

import com.leenhouse.backend1.dto.DailyRevenueResponse;
import com.leenhouse.backend1.dto.MonthlyRevenueResponse;
import com.leenhouse.backend1.entity.Order;
import com.leenhouse.backend1.entity.OrderStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Lấy danh sách đơn hàng của User kèm theo Sản phẩm (Items) và thông tin
    // Product
    @EntityGraph(attributePaths = { "items", "items.product" })
    List<Order> findByUserId(Long userId);

    // ADMIN - Lấy tất cả đơn hàng kèm theo Sản phẩm để hiển thị đầy đủ ở trang Quản
    // lý
    @EntityGraph(attributePaths = { "items", "items.product", "user" })
    @Query("SELECT o FROM Order o ORDER BY o.createdAt DESC")
    List<Order> findAllOrdersWithDetails();

    // ADMIN - đếm đơn theo trạng thái
    long countByStatus(OrderStatus status);

    // ADMIN - tổng doanh thu (chỉ tính đơn PAID)
    @Query("SELECT COALESCE(SUM(o.totalPrice), 0) FROM Order o WHERE o.status = com.leenhouse.backend1.entity.OrderStatus.PAID")
    double totalRevenue();

    // Doanh thu theo ngày
    @Query("""
            SELECT new com.leenhouse.backend1.dto.DailyRevenueResponse(
                o.createdAt,
                SUM(o.totalPrice)
            )
            FROM Order o
            WHERE o.status = com.leenhouse.backend1.entity.OrderStatus.PAID
            GROUP BY o.createdAt
            ORDER BY o.createdAt
            """)
    List<DailyRevenueResponse> revenueByDay();

    // Doanh thu theo tháng
    @Query("""
            SELECT new com.leenhouse.backend1.dto.MonthlyRevenueResponse(
                YEAR(o.createdAt),
                MONTH(o.createdAt),
                SUM(o.totalPrice)
            )
            FROM Order o
            WHERE o.status = com.leenhouse.backend1.entity.OrderStatus.PAID
            GROUP BY YEAR(o.createdAt), MONTH(o.createdAt)
            ORDER BY YEAR(o.createdAt), MONTH(o.createdAt)
            """)
    List<MonthlyRevenueResponse> revenueByMonth();
}
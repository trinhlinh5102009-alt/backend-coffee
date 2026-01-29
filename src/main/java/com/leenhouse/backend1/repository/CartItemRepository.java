package com.leenhouse.backend1.repository;

import com.leenhouse.backend1.entity.CartItem;
import com.leenhouse.backend1.entity.User;
import com.leenhouse.backend1.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    // Tìm tất cả món trong giỏ của 1 người
    List<CartItem> findByUser(User user);

    // Tìm xem món đó đã có trong giỏ của người đó chưa để tăng số lượng
    Optional<CartItem> findByUserAndProduct(User user, Product product);

    // Xóa toàn bộ giỏ hàng sau khi thanh toán
    void deleteByUser(User user);

    Optional<CartItem> findByUserAndProductAndSelectedSize(User user, Product product, String selectedSize);
}
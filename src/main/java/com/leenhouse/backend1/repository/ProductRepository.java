package com.leenhouse.backend1.repository;

import com.leenhouse.backend1.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // CLIENT: chỉ lấy món đang bán
    List<Product> findByActiveTrue();

    // CLIENT: lọc theo category
    List<Product> findByCategoryIdAndActiveTrue(Long categoryId);
}

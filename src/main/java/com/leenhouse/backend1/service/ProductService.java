package com.leenhouse.backend1.service;

import com.leenhouse.backend1.dto.ProductRequest;
import com.leenhouse.backend1.dto.ProductResponse;
import org.springframework.web.multipart.MultipartFile; // Thêm import này

import java.util.List;

public interface ProductService {

    // Thêm MultipartFile image vào đây
    ProductResponse create(ProductRequest request, MultipartFile image);

    ProductResponse update(Long id, ProductRequest request, MultipartFile image);

    void delete(Long id);

    List<ProductResponse> getAll();

    List<ProductResponse> getActive();

    List<ProductResponse> getByCategory(Long categoryId);

    ProductResponse getById(Long id);
}
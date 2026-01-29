package com.leenhouse.backend1.service;

import com.leenhouse.backend1.dto.CategoryRequest;
import com.leenhouse.backend1.dto.CategoryResponse;

import java.util.List;

public interface CategoryService {

    CategoryResponse create(CategoryRequest request);

    List<CategoryResponse> getAll();

    CategoryResponse update(Long id, CategoryRequest request);

    void delete(Long id);
}

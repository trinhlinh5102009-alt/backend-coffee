package com.leenhouse.backend1.controller;

import com.leenhouse.backend1.dto.CategoryRequest;
import com.leenhouse.backend1.dto.CategoryResponse;
import com.leenhouse.backend1.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@CrossOrigin("*")
public class CategoryController {

    private final CategoryService categoryService;

    // ADMIN
    @PostMapping
    public CategoryResponse create(@RequestBody CategoryRequest request) {
        return categoryService.create(request);
    }

    // ADMIN + CLIENT
    @GetMapping
    public List<CategoryResponse> getAll() {
        return categoryService.getAll();
    }

    // ADMIN
    @PutMapping("/{id}")
    public CategoryResponse update(
            @PathVariable Long id,
            @RequestBody CategoryRequest request) {
        return categoryService.update(id, request);
    }

    // ADMIN
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        categoryService.delete(id);
    }
}

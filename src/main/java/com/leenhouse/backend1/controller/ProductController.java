package com.leenhouse.backend1.controller;

import com.leenhouse.backend1.dto.ProductRequest;
import com.leenhouse.backend1.dto.ProductResponse;
import com.leenhouse.backend1.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile; // Thêm cái này

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@CrossOrigin("*")
public class ProductController {

    private final ProductService productService;

    // --- ADMIN: CREATE ---
    // Sửa @RequestBody thành @ModelAttribute để nhận FormData
    // Thêm @RequestParam MultipartFile để nhận file ảnh
    @PostMapping(consumes = { "multipart/form-data" })
    public ProductResponse create(
            @ModelAttribute ProductRequest request,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        return productService.create(request, image); // Nàng cần sửa Service để nhận thêm image
    }

    // --- ADMIN: UPDATE ---
    @PutMapping(value = "/{id}", consumes = { "multipart/form-data" })
    public ProductResponse update(
            @PathVariable Long id,
            @ModelAttribute ProductRequest request,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        return productService.update(id, request, image); // Nàng cần sửa Service để nhận thêm image
    }

    // Các phương thức GET và DELETE giữ nguyên vì chúng không nhận file
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        productService.delete(id);
    }

    @GetMapping
    public List<ProductResponse> getAll() {
        return productService.getAll();
    }

    @GetMapping("/active")
    public List<ProductResponse> getActive() {
        return productService.getActive();
    }

    @GetMapping("/category/{categoryId}")
    public List<ProductResponse> getByCategory(@PathVariable Long categoryId) {
        return productService.getByCategory(categoryId);
    }

    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable Long id) {
        return productService.getById(id);
    }
}
package com.leenhouse.backend1.service.impl;

import com.leenhouse.backend1.dto.ProductRequest;
import com.leenhouse.backend1.dto.ProductResponse;
import com.leenhouse.backend1.entity.Category;
import com.leenhouse.backend1.entity.Product;
import com.leenhouse.backend1.entity.ProductSize;
import com.leenhouse.backend1.repository.CategoryRepository;
import com.leenhouse.backend1.repository.ProductRepository;
import com.leenhouse.backend1.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j // Để ghi log kiểm tra dữ liệu
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    private final String UPLOAD_DIR = "uploads/";

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request, MultipartFile image) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        String fileName = null;
        if (image != null && !image.isEmpty()) {
            fileName = saveFile(image);
        }

        // Tạo Product trước
        Product product = Product.builder()
                .name(request.getName())
                .price(request.getPrice())
                .imageUrl(fileName)
                .active(request.isActive())
                .category(category)
                .sizes(new ArrayList<>())
                .build();

        // Thêm Size (Nếu có) - Giá ở đây là giá riêng của món này
        if (request.getSizes() != null && !request.getSizes().isEmpty()) {
            List<ProductSize> sizes = request.getSizes().stream()
                    .map(s -> ProductSize.builder()
                            .sizeName(s.getSizeName())
                            .price(s.getPrice()) // Lưu giá từ App gửi lên
                            .product(product) // Gắn đúng ID sản phẩm này
                            .build())
                    .collect(Collectors.toList());
            product.getSizes().addAll(sizes);
        }

        Product savedProduct = productRepository.save(product);
        return map(savedProduct);
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request, MultipartFile image) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        if (image != null && !image.isEmpty()) {
            product.setImageUrl(saveFile(image));
        }

        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setActive(request.isActive());
        product.setCategory(category);

        // 🌟 XỬ LÝ SIZE: Xóa cũ, thêm mới để đảm bảo cập nhật đúng giá riêng
        if (request.getSizes() != null) {
            // Xóa toàn bộ size cũ trong list của Hibernate
            // Lưu ý: Cần orphanRemoval = true ở Entity Product để database tự delete
            product.getSizes().clear();

            List<ProductSize> newSizes = request.getSizes().stream()
                    .map(s -> ProductSize.builder()
                            .sizeName(s.getSizeName())
                            .price(s.getPrice()) // Lưu giá mới cho món này
                            .product(product)
                            .build())
                    .collect(Collectors.toList());

            product.getSizes().addAll(newSizes);
        }

        Product updatedProduct = productRepository.save(product);
        return map(updatedProduct);
    }

    private String saveFile(MultipartFile file) {
        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath))
                Files.createDirectories(uploadPath);
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        } catch (IOException e) {
            throw new RuntimeException("Could not save image file: " + e.getMessage());
        }
    }

    @Override
    public void delete(Long id) {
        productRepository.deleteById(id);
    }

    @Override
    public List<ProductResponse> getAll() {
        return productRepository.findAll().stream().map(this::map).toList();
    }

    @Override
    public List<ProductResponse> getActive() {
        return productRepository.findByActiveTrue().stream().map(this::map).toList();
    }

    @Override
    public List<ProductResponse> getByCategory(Long categoryId) {
        return productRepository.findByCategoryIdAndActiveTrue(categoryId).stream().map(this::map).toList();
    }

    @Override
    public ProductResponse getById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return map(product);
    }

    private ProductResponse map(Product p) {
        List<ProductResponse.ProductSizeDTO> sizeDTOs = new ArrayList<>();
        if (p.getSizes() != null) {
            sizeDTOs = p.getSizes().stream()
                    .map(s -> ProductResponse.ProductSizeDTO.builder()
                            .id(s.getId())
                            .sizeName(s.getSizeName())
                            .price(s.getPrice()) // Trả về giá của riêng món này
                            .build())
                    .collect(Collectors.toList());
        }

        return ProductResponse.builder()
                .id(p.getId())
                .name(p.getName())
                .price(p.getPrice())
                .imageUrl(p.getImageUrl())
                .active(p.isActive())
                .categoryId(p.getCategory().getId())
                .categoryName(p.getCategory().getName())
                .sizes(sizeDTOs)
                .build();
    }
}
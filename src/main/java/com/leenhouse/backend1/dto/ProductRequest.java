package com.leenhouse.backend1.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    private String name;
    private double price;
    private String imageUrl;
    private Long categoryId;
    private boolean active;

    // Danh sách size gửi kèm từ Admin App
    private List<ProductSizeDTO> sizes;

    @Data
    @Builder // Thêm Builder để dễ khởi tạo object con
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductSizeDTO {
        private String sizeName;
        private double price;
    }
}
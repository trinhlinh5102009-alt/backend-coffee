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
public class ProductResponse {

    private Long id;
    private String name;
    private double price;
    private String imageUrl;
    private boolean active;

    private Long categoryId;
    private String categoryName;

    private List<ProductSizeDTO> sizes;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductSizeDTO {
        private Long id;
        private String sizeName;
        private double price;
    }
}
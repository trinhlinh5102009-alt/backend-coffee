package com.leenhouse.backend1.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartRequest {
    private Long productId;
    private int quantity;

    private String selectedSize;
}
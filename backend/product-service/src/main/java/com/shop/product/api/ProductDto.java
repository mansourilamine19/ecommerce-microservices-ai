package com.shop.product.api;

import java.math.BigDecimal;

import com.shop.product.domain.Product;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProductDto(Long id,
                         @NotBlank String sku,
                         @NotBlank String name,
                         String description,
                         @NotNull @DecimalMin("0.0") BigDecimal price,
                         String category,
                         String imageUrl) {

    public static ProductDto of(Product p) {
        return new ProductDto(p.getId(), p.getSku(), p.getName(), p.getDescription(),
                p.getPrice(), p.getCategory(), p.getImageUrl());
    }
}

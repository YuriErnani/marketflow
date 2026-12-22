package br.com.marketflow.catalog.dto;

import br.com.marketflow.catalog.entity.Product;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponseDTO(
        Long id,
        String name,
        String description,
        BigDecimal price,
        boolean active,
        Long categoryId,
        String categoryName,
        Instant createdAt
) {

    public static ProductResponseDTO from(Product product) {
        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.isActive(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getCreatedAt()
        );
    }

}
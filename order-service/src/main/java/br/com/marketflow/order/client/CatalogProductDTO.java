package br.com.marketflow.order.client;

import java.math.BigDecimal;

public record CatalogProductDTO(

        Long id,
        String name,
        BigDecimal price,
        boolean active

) {}
package br.com.marketflow.order.dto;

import br.com.marketflow.order.client.CatalogProductDTO;
import br.com.marketflow.order.entity.CartItem;

import java.math.BigDecimal;

public record CartItemResponseDTO(
        Long productId,
        String name,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal subtotal,
        boolean available
) {

    public static CartItemResponseDTO available(CartItem item, CatalogProductDTO product) {
        var subtotal = product.price().multiply(BigDecimal.valueOf(item.getQuantity()));

        return new CartItemResponseDTO(item.getProductId(), product.name(), product.price(), item.getQuantity(), subtotal, true);
    }

    public static CartItemResponseDTO unavailable(CartItem item) {
        return new CartItemResponseDTO(item.getProductId(), null, null, item.getQuantity(), BigDecimal.ZERO, false);
    }

}
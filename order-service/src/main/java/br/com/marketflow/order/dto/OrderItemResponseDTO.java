package br.com.marketflow.order.dto;

import br.com.marketflow.order.entity.OrderItem;

import java.math.BigDecimal;

public record OrderItemResponseDTO(
        Long productId,
        String productName,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal subtotal
) {

    public static OrderItemResponseDTO from(OrderItem item) {
        return new OrderItemResponseDTO(item.getProductId(), item.getProductName(), item.getUnitPrice(), item.getQuantity(), item.getSubtotal());
    }

}
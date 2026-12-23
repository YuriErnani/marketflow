package br.com.marketflow.order.dto;

import br.com.marketflow.order.entity.Order;
import br.com.marketflow.order.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderSummaryResponseDTO(
        Long id,
        Long userId,
        OrderStatus status,
        BigDecimal total,
        Instant createdAt
) {

    public static OrderSummaryResponseDTO from(Order order) {
        return new OrderSummaryResponseDTO(order.getId(), order.getUserId(), order.getStatus(), order.getTotal(), order.getCreatedAt());
    }

}
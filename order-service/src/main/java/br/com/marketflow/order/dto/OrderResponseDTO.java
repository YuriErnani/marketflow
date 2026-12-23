package br.com.marketflow.order.dto;

import br.com.marketflow.order.entity.Order;
import br.com.marketflow.order.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponseDTO(
        Long id,
        OrderStatus status,
        BigDecimal total,
        Instant createdAt,
        List<OrderItemResponseDTO> items
) {

    public static OrderResponseDTO from(Order order) {
        var items = order
                .getItems()
                .stream()
                .map(OrderItemResponseDTO::from)
                .toList();

        return new OrderResponseDTO(order.getId(), order.getStatus(), order.getTotal(), order.getCreatedAt(), items);
    }

}
package br.com.marketflow.inventory.dto;

import br.com.marketflow.inventory.entity.MovementType;
import br.com.marketflow.inventory.entity.StockMovement;

import java.time.Instant;

public record StockMovementResponseDTO(
        Long id,
        MovementType type,
        int quantity,
        Long orderId,
        Instant createdAt
) {

    public static StockMovementResponseDTO from(StockMovement movement) {
        return new StockMovementResponseDTO(
                movement.getId(),
                movement.getType(),
                movement.getQuantity(),
                movement.getOrderId(),
                movement.getCreatedAt());
    }

}
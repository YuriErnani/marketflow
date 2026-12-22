package br.com.marketflow.inventory.dto;

import br.com.marketflow.inventory.entity.Stock;

public record StockResponseDTO(
        Long productId,
        int availableQuantity,
        int reservedQuantity
) {

    public static StockResponseDTO from(Stock stock) {
        return new StockResponseDTO(stock.getProductId(), stock.getAvailableQuantity(), stock.getReservedQuantity());
    }

}
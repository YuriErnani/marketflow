package br.com.marketflow.inventory.exception;

import lombok.Getter;

@Getter
public class InsufficientStockException extends RuntimeException {

    private final Long productId;
    private final int available;
    private final int requested;

    public InsufficientStockException(Long productId, int available, int requested) {
        super("Insufficient stock for product " + productId + ".");
        this.productId = productId;
        this.available = available;
        this.requested = requested;
    }

}
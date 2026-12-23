package br.com.marketflow.order.exception;

import lombok.Getter;

@Getter
public class OutOfStockException extends RuntimeException {

    private final Long productId;

    public OutOfStockException(Long productId) {
        super(productId != null
                ? "Product " + productId + " does not have enough stock."
                : "One or more products in your cart are out of stock.");
        this.productId = productId;
    }

}
package br.com.marketflow.order.exception;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException() {
        super("Product not found or unavailable.");
    }

}
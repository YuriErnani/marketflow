package br.com.marketflow.order.exception;

public class CartItemNotFoundException extends RuntimeException {

    public CartItemNotFoundException() {
        super("This product is not in your cart.");
    }

}
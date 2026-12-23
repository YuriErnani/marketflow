package br.com.marketflow.order.exception;

public class QuantityLimitExceededException extends RuntimeException {

    public QuantityLimitExceededException(int limit) {
        super("Each product can have at most " + limit + " units in the cart.");
    }

}
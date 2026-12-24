package br.com.marketflow.order.exception;

public class PaymentDeclinedException extends RuntimeException {

    public PaymentDeclinedException(String reason) {
        super(reason != null ? reason : "The payment was declined.");
    }

}
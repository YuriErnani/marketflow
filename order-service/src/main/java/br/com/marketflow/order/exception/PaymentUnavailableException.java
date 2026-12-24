package br.com.marketflow.order.exception;

public class PaymentUnavailableException extends RuntimeException {

    public PaymentUnavailableException() {
        super("The payment service is unavailable right now. Please try again later.");
    }

}
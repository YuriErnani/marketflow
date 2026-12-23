package br.com.marketflow.order.exception;

public class StatusNotAllowedException extends RuntimeException {

    public StatusNotAllowedException() {
        super("Admins can only set SHIPPED or DELIVERED. Use the cancel endpoint to cancel an order.");
    }

}
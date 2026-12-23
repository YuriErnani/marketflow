package br.com.marketflow.order.exception;

public class InventoryUnavailableException extends RuntimeException {

    public InventoryUnavailableException() {
        super("The inventory is unavailable right now. Please try again later.");
    }

}
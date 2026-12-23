package br.com.marketflow.order.exception;

public class CatalogUnavailableException extends RuntimeException {

    public CatalogUnavailableException() {
        super("The catalog is unavailable right now. Please try again later.");
    }

}
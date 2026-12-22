package br.com.marketflow.catalog.exception;

public class InvalidSortException extends RuntimeException {

    public InvalidSortException(String field) {
        super("Sorting by '" + field + "' is not allowed. Use name, price or createdAt.");
    }

}
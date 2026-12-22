package br.com.marketflow.catalog.exception;

public class CategoryAlreadyExistsException extends RuntimeException {

    public CategoryAlreadyExistsException() {
        super("A category with this name already exists.");
    }

}
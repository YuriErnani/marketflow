package br.com.marketflow.user.exception;

public class AdminCannotBeDeactivatedException extends RuntimeException {

    public AdminCannotBeDeactivatedException() {
        super("Administrator accounts cannot be deactivated.");
    }

}
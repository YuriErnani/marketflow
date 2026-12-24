package br.com.marketflow.inventory.exception;

public class ReservationClosedException extends RuntimeException {

    public ReservationClosedException(String message) {
        super(message);
    }

}
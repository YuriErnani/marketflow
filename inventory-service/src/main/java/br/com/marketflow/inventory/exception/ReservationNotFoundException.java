package br.com.marketflow.inventory.exception;

public class ReservationNotFoundException extends RuntimeException {

    public ReservationNotFoundException() {
        super("No reservation was found for this order.");
    }

}
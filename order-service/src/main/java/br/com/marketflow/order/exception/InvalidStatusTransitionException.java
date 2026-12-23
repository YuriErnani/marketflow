package br.com.marketflow.order.exception;

import br.com.marketflow.order.entity.OrderStatus;
import lombok.Getter;

@Getter
public class InvalidStatusTransitionException extends RuntimeException {

    private final OrderStatus currentStatus;
    private final OrderStatus requestedStatus;

    public InvalidStatusTransitionException(OrderStatus currentStatus, OrderStatus requestedStatus) {
        super("An order cannot go from " + currentStatus + " to " + requestedStatus + ".");
        this.currentStatus = currentStatus;
        this.requestedStatus = requestedStatus;
    }

}
package br.com.marketflow.order.entity;

public enum OrderStatus {

    PENDING,
    PAID,
    SHIPPED,
    DELIVERED,
    CANCELED;

    public boolean canTransitionTo(OrderStatus next) {
        return switch (this) {
            case PENDING -> next == PAID || next == CANCELED;
            case PAID -> next == SHIPPED;
            case SHIPPED -> next == DELIVERED;
            case DELIVERED, CANCELED -> false;
        };
    }

}
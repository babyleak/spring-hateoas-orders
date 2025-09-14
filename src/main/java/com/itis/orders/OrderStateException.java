package com.itis.orders;

public class OrderStateException extends RuntimeException {
    public OrderStateException(Long id, OrderStatus expectedFrom, String action, OrderStatus actual) {
        super("Order " + id + ": cannot " + action + " from status " + actual +
                (expectedFrom != null ? " (expected from " + expectedFrom + ")" : ""));
    }
}

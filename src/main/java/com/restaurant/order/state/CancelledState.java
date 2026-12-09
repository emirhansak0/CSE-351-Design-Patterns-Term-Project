package com.restaurant.order.state;

import com.restaurant.order.Order;

/** ConcreteState in the State pattern: final state, the order was cancelled. No further transitions. */
public class CancelledState implements OrderState {

    public static final String NAME = "CANCELLED";

    @Override
    public void next(Order order) {
        throw new IllegalStateException("Order #" + order.getId() + " was CANCELLED and cannot move forward.");
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Order #" + order.getId() + " is already CANCELLED.");
    }

    @Override
    public String getName() {
        return NAME;
    }
}

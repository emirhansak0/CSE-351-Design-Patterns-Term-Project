package com.restaurant.order.state;

import com.restaurant.order.Order;

/** ConcreteState in the State pattern: final state, the order has been handed to the customer. No further transitions. */
public class DeliveredState implements OrderState {

    public static final String NAME = "DELIVERED";

    @Override
    public void next(Order order) {
        throw new IllegalStateException("Order #" + order.getId() + " is already DELIVERED; there is no next state.");
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Order #" + order.getId() + " is already DELIVERED and cannot be cancelled.");
    }

    @Override
    public String getName() {
        return NAME;
    }
}

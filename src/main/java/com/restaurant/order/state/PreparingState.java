package com.restaurant.order.state;

import com.restaurant.order.Order;

/** ConcreteState in the State pattern: the kitchen is preparing the order. Can move to READY; cancellation is rejected. */
public class PreparingState implements OrderState {

    public static final String NAME = "PREPARING";

    @Override
    public void next(Order order) {
        order.setState(new ReadyState());
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Order #" + order.getId() + " cannot be cancelled: the kitchen is already preparing it.");
    }

    @Override
    public String getName() {
        return NAME;
    }
}

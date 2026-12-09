package com.restaurant.order.state;

import com.restaurant.order.Order;

/** ConcreteState in the State pattern: the order is ready to be served. Can move to DELIVERED; cancellation is rejected. */
public class ReadyState implements OrderState {

    public static final String NAME = "READY";

    @Override
    public void next(Order order) {
        order.setState(new DeliveredState());
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Order #" + order.getId() + " cannot be cancelled: it is already READY.");
    }

    @Override
    public String getName() {
        return NAME;
    }
}

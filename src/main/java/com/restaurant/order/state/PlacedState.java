package com.restaurant.order.state;

import com.restaurant.order.Order;

/** ConcreteState in the State pattern: order has been taken and is waiting for the kitchen. Can move to PREPARING or be CANCELLED. */
public class PlacedState implements OrderState {

    public static final String NAME = "PLACED";

    @Override
    public void next(Order order) {
        order.setState(new PreparingState());
    }

    @Override
    public void cancel(Order order) {
        order.setState(new CancelledState());
    }

    @Override
    public String getName() {
        return NAME;
    }
}

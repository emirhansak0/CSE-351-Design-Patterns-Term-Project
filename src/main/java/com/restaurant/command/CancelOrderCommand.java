package com.restaurant.command;

import com.restaurant.kitchen.Kitchen;
import com.restaurant.order.Order;

import java.util.Objects;

/**
 * ConcreteCommand in the Command pattern: cancels an order and takes it out of the
 * kitchen queue. The order's state decides whether cancelling is allowed. Not undoable.
 */
public class CancelOrderCommand implements Command {

    private final Order order;
    private final Kitchen kitchen;

    public CancelOrderCommand(Order order, Kitchen kitchen) {
        this.order = Objects.requireNonNull(order, "Order must not be null");
        this.kitchen = Objects.requireNonNull(kitchen, "Kitchen must not be null");
    }

    @Override
    public void execute() {
        order.cancel();
        kitchen.remove(order);
    }

    @Override
    public void undo() {
        throw new UnsupportedOperationException("Cancelling order #" + order.getId() + " cannot be undone.");
    }

    @Override
    public String toString() {
        return "Cancel order #" + order.getId();
    }
}

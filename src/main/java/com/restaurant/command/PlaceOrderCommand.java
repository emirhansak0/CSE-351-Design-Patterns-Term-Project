package com.restaurant.command;

import com.restaurant.kitchen.Kitchen;
import com.restaurant.order.Order;
import com.restaurant.order.state.PlacedState;

import java.util.Objects;

/**
 * ConcreteCommand in the Command pattern: sends an order to the kitchen queue.
 * Undo is only possible while the kitchen has not started the order (still PLACED).
 */
public class PlaceOrderCommand implements Command {

    private final Order order;
    private final Kitchen kitchen;

    public PlaceOrderCommand(Order order, Kitchen kitchen) {
        this.order = Objects.requireNonNull(order, "Order must not be null");
        this.kitchen = Objects.requireNonNull(kitchen, "Kitchen must not be null");
    }

    @Override
    public void execute() {
        kitchen.enqueue(order);
    }

    @Override
    public void undo() {
        if (!(order.getState() instanceof PlacedState)) {
            throw new IllegalStateException("Cannot undo placing order #" + order.getId()
                    + ": it is already " + order.getStatusName() + ".");
        }
        kitchen.remove(order);
    }

    @Override
    public String toString() {
        return "Place order #" + order.getId();
    }
}

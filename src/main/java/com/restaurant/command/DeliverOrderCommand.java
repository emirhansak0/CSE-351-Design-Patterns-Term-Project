package com.restaurant.command;

import com.restaurant.order.Order;
import com.restaurant.order.state.ReadyState;

import java.util.Objects;

/**
 * ConcreteCommand in the Command pattern: hands a READY order to the customer
 * (READY -> DELIVERED). Delivering an order that is not READY is rejected. Not undoable.
 */
public class DeliverOrderCommand implements Command {

    private final Order order;

    public DeliverOrderCommand(Order order) {
        this.order = Objects.requireNonNull(order, "Order must not be null");
    }

    @Override
    public void execute() {
        // Guard needed because next() on e.g. a PLACED order would move it to PREPARING, not deliver it.
        if (!(order.getState() instanceof ReadyState)) {
            throw new IllegalStateException("Order #" + order.getId() + " cannot be delivered: it is "
                    + order.getStatusName() + ", not READY.");
        }
        order.next();
    }

    @Override
    public void undo() {
        throw new UnsupportedOperationException("Delivering order #" + order.getId() + " cannot be undone.");
    }

    @Override
    public String toString() {
        return "Deliver order #" + order.getId();
    }
}

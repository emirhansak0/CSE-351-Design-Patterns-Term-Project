package com.restaurant.observer;

import com.restaurant.order.Order;
import com.restaurant.order.state.ReadyState;

import java.io.PrintStream;
import java.util.Objects;

/** ConcreteObserver in the Observer pattern: alerts the waiter, loudly when an order is ready to be served. */
public class WaiterNotifier implements OrderObserver {

    private static final String PREFIX = "[WAITER NOTIFIER]";

    private final PrintStream out;

    public WaiterNotifier() {
        this(System.out);
    }

    public WaiterNotifier(PrintStream out) {
        this.out = Objects.requireNonNull(out, "Output stream must not be null");
    }

    @Override
    public void onStatusChanged(Order order, String from, String to) {
        if (ReadyState.NAME.equals(to)) {
            out.println(PREFIX + " Order #" + order.getId() + " is READY, please serve " + order.getLabel() + "!");
        } else {
            out.println(PREFIX + " Order #" + order.getId() + " is now " + to + ".");
        }
    }
}

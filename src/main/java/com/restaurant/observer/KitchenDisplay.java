package com.restaurant.observer;

import com.restaurant.order.Order;

import java.io.PrintStream;
import java.util.Objects;

/** ConcreteObserver in the Observer pattern: screen in the kitchen showing every status change. */
public class KitchenDisplay implements OrderObserver {

    private static final String PREFIX = "[KITCHEN DISPLAY]";

    private final PrintStream out;

    public KitchenDisplay() {
        this(System.out);
    }

    public KitchenDisplay(PrintStream out) {
        this.out = Objects.requireNonNull(out, "Output stream must not be null");
    }

    @Override
    public void onStatusChanged(Order order, String from, String to) {
        out.println(PREFIX + " Order #" + order.getId() + " (" + order.getLabel() + "): "
                + from + " -> " + to);
    }
}

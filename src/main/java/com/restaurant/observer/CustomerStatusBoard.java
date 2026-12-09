package com.restaurant.observer;

import com.restaurant.order.Order;

import java.io.PrintStream;
import java.util.Objects;

/** ConcreteObserver in the Observer pattern: public board where customers follow their order. */
public class CustomerStatusBoard implements OrderObserver {

    private static final String PREFIX = "[CUSTOMER BOARD]";

    private final PrintStream out;

    public CustomerStatusBoard() {
        this(System.out);
    }

    public CustomerStatusBoard(PrintStream out) {
        this.out = Objects.requireNonNull(out, "Output stream must not be null");
    }

    @Override
    public void onStatusChanged(Order order, String from, String to) {
        out.println(PREFIX + " " + order.getLabel() + ", order #" + order.getId() + ": " + to);
    }
}

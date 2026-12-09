package com.restaurant.observer;

import com.restaurant.menu.Burger;
import com.restaurant.order.Order;
import com.restaurant.order.OrderBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObserverTest {

    /** Test double that records every notification it receives. */
    private static final class RecordingObserver implements OrderObserver {
        final List<String> events = new ArrayList<>();

        @Override
        public void onStatusChanged(Order order, String from, String to) {
            events.add(order.getId() + ":" + from + "->" + to);
        }
    }

    private Order order;
    private RecordingObserver observer;

    @BeforeEach
    void setUp() {
        order = new OrderBuilder().forTable(2).addItem(new Burger()).build();
        observer = new RecordingObserver();
        order.attach(observer);
    }

    @Test
    void observerReceivesFromAndToStates() {
        order.next();
        order.next();
        assertEquals(List.of(
                order.getId() + ":PLACED->PREPARING",
                order.getId() + ":PREPARING->READY"), observer.events);
    }

    @Test
    void detachedObserverIsNotNotified() {
        order.detach(observer);
        order.next();
        assertTrue(observer.events.isEmpty());
    }

    @Test
    void rejectedTransitionDoesNotNotify() {
        order.next();
        observer.events.clear();
        try {
            order.cancel();
        } catch (IllegalStateException expected) {
            // PREPARING orders cannot be cancelled
        }
        assertTrue(observer.events.isEmpty());
    }

    @Test
    void attachingSameObserverTwiceNotifiesOnce() {
        order.attach(observer);
        order.next();
        assertEquals(1, observer.events.size());
    }

    @Test
    void concreteObserversPrintPrefixedLines() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        order.attach(new KitchenDisplay(out));
        order.attach(new WaiterNotifier(out));
        order.attach(new CustomerStatusBoard(out));

        order.next();
        order.next();

        String printed = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(printed.contains("[KITCHEN DISPLAY]"));
        assertTrue(printed.contains("[WAITER NOTIFIER]"));
        assertTrue(printed.contains("[CUSTOMER BOARD]"));
        assertTrue(printed.contains("is READY"));
    }
}

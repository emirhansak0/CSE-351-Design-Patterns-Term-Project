package com.restaurant.order;

import com.restaurant.menu.Burger;
import com.restaurant.order.state.CancelledState;
import com.restaurant.order.state.DeliveredState;
import com.restaurant.order.state.PlacedState;
import com.restaurant.order.state.PreparingState;
import com.restaurant.order.state.ReadyState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderStateTest {

    private Order newOrder() {
        return new OrderBuilder().forTable(1).addItem(new Burger()).build();
    }

    @Test
    void happyPathGoesFromPlacedToDelivered() {
        Order order = newOrder();
        assertEquals(PlacedState.NAME, order.getStatusName());
        order.next();
        assertEquals(PreparingState.NAME, order.getStatusName());
        order.next();
        assertEquals(ReadyState.NAME, order.getStatusName());
        order.next();
        assertEquals(DeliveredState.NAME, order.getStatusName());
    }

    @Test
    void placedOrderCanBeCancelled() {
        Order order = newOrder();
        order.cancel();
        assertEquals(CancelledState.NAME, order.getStatusName());
    }

    @Test
    void preparingOrderCannotBeCancelled() {
        Order order = newOrder();
        order.next();
        assertThrows(IllegalStateException.class, order::cancel);
        assertEquals(PreparingState.NAME, order.getStatusName());
    }

    @Test
    void readyOrderCannotBeCancelled() {
        Order order = newOrder();
        order.next();
        order.next();
        assertThrows(IllegalStateException.class, order::cancel);
    }

    @Test
    void deliveredOrderIsFinal() {
        Order order = newOrder();
        order.next();
        order.next();
        order.next();
        assertThrows(IllegalStateException.class, order::next);
        assertThrows(IllegalStateException.class, order::cancel);
    }

    @Test
    void cancelledOrderIsFinal() {
        Order order = newOrder();
        order.cancel();
        assertThrows(IllegalStateException.class, order::next);
        assertThrows(IllegalStateException.class, order::cancel);
    }
}

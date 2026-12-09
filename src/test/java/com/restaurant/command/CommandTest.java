package com.restaurant.command;

import com.restaurant.kitchen.Kitchen;
import com.restaurant.menu.Burger;
import com.restaurant.order.Order;
import com.restaurant.order.OrderBuilder;
import com.restaurant.order.state.CancelledState;
import com.restaurant.order.state.DeliveredState;
import com.restaurant.order.state.PreparingState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandTest {

    private Kitchen kitchen;
    private WaiterTerminal terminal;
    private Order order;

    @BeforeEach
    void setUp() {
        kitchen = new Kitchen();
        terminal = new WaiterTerminal();
        order = new OrderBuilder().forTable(5).addItem(new Burger()).build();
    }

    @Test
    void placeCommandEnqueuesOrder() {
        terminal.executeCommand(new PlaceOrderCommand(order, kitchen));
        assertEquals(List.of(order), kitchen.getQueue());
        assertEquals(1, terminal.getHistory().size());
    }

    @Test
    void undoRemovesOrderFromQueue() {
        Command place = new PlaceOrderCommand(order, kitchen);
        terminal.executeCommand(place);

        assertSame(place, terminal.undoLast());
        assertTrue(kitchen.getQueue().isEmpty());
        assertTrue(terminal.getHistory().isEmpty());
    }

    @Test
    void undoAfterKitchenStartedFails() {
        terminal.executeCommand(new PlaceOrderCommand(order, kitchen));
        kitchen.startNext();

        assertThrows(IllegalStateException.class, terminal::undoLast);
        assertEquals(PreparingState.NAME, order.getStatusName());
        assertEquals(1, terminal.getHistory().size(), "rejected undo keeps the command in history");
    }

    @Test
    void undoWithEmptyHistoryFails() {
        assertThrows(IllegalStateException.class, terminal::undoLast);
    }

    @Test
    void placingSameOrderTwiceIsRejected() {
        terminal.executeCommand(new PlaceOrderCommand(order, kitchen));
        assertThrows(IllegalStateException.class,
                () -> terminal.executeCommand(new PlaceOrderCommand(order, kitchen)));
        assertEquals(1, terminal.getHistory().size(), "failed command is not recorded");
    }

    @Test
    void cancelCommandCancelsAndRemovesFromQueue() {
        terminal.executeCommand(new PlaceOrderCommand(order, kitchen));
        terminal.executeCommand(new CancelOrderCommand(order, kitchen));

        assertEquals(CancelledState.NAME, order.getStatusName());
        assertFalse(kitchen.isQueued(order));
        assertThrows(UnsupportedOperationException.class, terminal::undoLast);
    }

    @Test
    void deliverBeforeReadyIsRejected() {
        terminal.executeCommand(new PlaceOrderCommand(order, kitchen));
        assertThrows(IllegalStateException.class,
                () -> terminal.executeCommand(new DeliverOrderCommand(order)));
        kitchen.startNext();
        assertThrows(IllegalStateException.class,
                () -> terminal.executeCommand(new DeliverOrderCommand(order)));
    }

    @Test
    void fullFlowThroughKitchenToDelivery() {
        terminal.executeCommand(new PlaceOrderCommand(order, kitchen));
        assertSame(order, kitchen.startNext());
        assertEquals(List.of(order), kitchen.getInProgress());
        kitchen.markReady(order.getId());
        assertTrue(kitchen.getInProgress().isEmpty());
        terminal.executeCommand(new DeliverOrderCommand(order));
        assertEquals(DeliveredState.NAME, order.getStatusName());
    }

    @Test
    void kitchenServesOrdersInFifoOrder() {
        Order second = new OrderBuilder().takeaway("Ali").addItem(new Burger()).build();
        terminal.executeCommand(new PlaceOrderCommand(order, kitchen));
        terminal.executeCommand(new PlaceOrderCommand(second, kitchen));
        assertSame(order, kitchen.startNext());
        assertSame(second, kitchen.startNext());
        assertThrows(IllegalStateException.class, kitchen::startNext);
    }
}

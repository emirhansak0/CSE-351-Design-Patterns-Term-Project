package com.restaurant.kitchen;

import com.restaurant.order.Order;
import com.restaurant.order.state.PlacedState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

/**
 * Receiver in the Command pattern: owns the FIFO queue of placed orders and the list
 * of orders currently being prepared. Commands call into it to do the real work.
 */
public class Kitchen {

    private final Queue<Order> queue = new ArrayDeque<>();
    private final List<Order> inProgress = new ArrayList<>();

    /**
     * Adds a placed order to the end of the queue.
     *
     * @throws IllegalStateException if the order is not PLACED or is already queued
     */
    public void enqueue(Order order) {
        Objects.requireNonNull(order, "Order must not be null");
        if (!(order.getState() instanceof PlacedState)) {
            throw new IllegalStateException("Only PLACED orders can be sent to the kitchen; order #"
                    + order.getId() + " is " + order.getStatusName() + ".");
        }
        if (queue.contains(order)) {
            throw new IllegalStateException("Order #" + order.getId() + " is already in the kitchen queue.");
        }
        queue.add(order);
    }

    /** Removes an order from the waiting queue. @return true if it was in the queue */
    public boolean remove(Order order) {
        return queue.remove(order);
    }

    /** @return true if the order is waiting in the queue */
    public boolean isQueued(Order order) {
        return queue.contains(order);
    }

    /**
     * Takes the order at the head of the queue and moves it to PREPARING.
     *
     * @throws IllegalStateException if the queue is empty
     */
    public Order startNext() {
        Order order = queue.peek();
        if (order == null) {
            throw new IllegalStateException("The kitchen queue is empty.");
        }
        order.next();
        queue.poll();
        inProgress.add(order);
        return order;
    }

    /**
     * Marks an order that is being prepared as READY.
     *
     * @throws IllegalArgumentException if no order with that id is being prepared
     */
    public Order markReady(int orderId) {
        Order order = inProgress.stream()
                .filter(o -> o.getId() == orderId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Order #" + orderId + " is not being prepared in the kitchen."));
        order.next();
        inProgress.remove(order);
        return order;
    }

    /** @return snapshot of waiting orders, head of the queue first */
    public List<Order> getQueue() {
        return List.copyOf(queue);
    }

    /** @return snapshot of orders currently being prepared */
    public List<Order> getInProgress() {
        return List.copyOf(inProgress);
    }
}

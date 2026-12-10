package com.restaurant.order;

import com.restaurant.menu.MenuItem;
import com.restaurant.observer.OrderObserver;
import com.restaurant.order.state.OrderState;
import com.restaurant.order.state.PlacedState;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Product in the Builder pattern, Context in the State pattern and Subject in the
 * Observer pattern; also a Receiver for CancelOrderCommand and DeliverOrderCommand in the
 * Command pattern. An order delegates its lifecycle behaviour to its current
 * {@link OrderState} and notifies attached {@link OrderObserver}s on every state change.
 * Instances can only be created through {@link OrderBuilder}.
 */
public class Order {

    private static final AtomicInteger ID_SEQUENCE = new AtomicInteger(1);
    private static final int MONEY_SCALE = 2;

    private final int id;
    private final OrderType type;
    private final int tableNumber;
    private final String customerName;
    private final List<MenuItem> items;
    private final String note;
    private final List<OrderObserver> observers = new ArrayList<>();
    private OrderState state;

    /** Package-private: only {@link OrderBuilder} may create orders. */
    Order(OrderType type, int tableNumber, String customerName, List<MenuItem> items, String note) {
        this.id = ID_SEQUENCE.getAndIncrement();
        this.type = type;
        this.tableNumber = tableNumber;
        this.customerName = customerName;
        this.items = List.copyOf(items);
        this.note = note;
        this.state = new PlacedState();
    }

    // ---------- State pattern (Context) ----------

    /** Moves the order to its next lifecycle state; the current state decides what that is. */
    public void next() {
        state.next(this);
    }

    /** Cancels the order; the current state decides whether that is allowed. */
    public void cancel() {
        state.cancel(this);
    }

    /**
     * Replaces the current state and notifies observers. Intended to be called only by
     * {@link OrderState} implementations (public because they live in a sub-package).
     */
    public void setState(OrderState newState) {
        Objects.requireNonNull(newState, "State must not be null");
        String from = state.getName();
        this.state = newState;
        notifyObservers(from, newState.getName());
    }

    public OrderState getState() {
        return state;
    }

    public String getStatusName() {
        return state.getName();
    }

    // ---------- Observer pattern (Subject) ----------

    public void attach(OrderObserver observer) {
        Objects.requireNonNull(observer, "Observer must not be null");
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void detach(OrderObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(String from, String to) {
        // Iterate over a snapshot so an observer may detach itself during notification.
        for (OrderObserver observer : List.copyOf(observers)) {
            observer.onStatusChanged(this, from, to);
        }
    }

    // ---------- Order data ----------

    public BigDecimal getTotal() {
        return items.stream()
                .map(MenuItem::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    /** @return short label identifying who the order is for, e.g. "Table 5" or "Takeaway (Ali)" */
    public String getLabel() {
        return type == OrderType.DINE_IN
                ? "Table " + tableNumber
                : "Takeaway (" + customerName + ")";
    }

    public int getId() {
        return id;
    }

    public OrderType getType() {
        return type;
    }

    /** @return table number for dine-in orders, 0 for takeaway orders */
    public int getTableNumber() {
        return tableNumber;
    }

    /** @return customer name for takeaway orders, {@code null} for dine-in orders */
    public String getCustomerName() {
        return customerName;
    }

    public List<MenuItem> getItems() {
        return items;
    }

    /** @return free-text note, or {@code null} if none was given */
    public String getNote() {
        return note;
    }

    @Override
    public String toString() {
        return "Order #" + id + " [" + getStatusName() + "] " + getLabel()
                + ", " + items.size() + " item(s), total $" + getTotal();
    }
}

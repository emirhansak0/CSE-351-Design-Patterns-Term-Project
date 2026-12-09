package com.restaurant.order;

import com.restaurant.menu.MenuItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Builder in the Builder pattern: assembles an {@link Order} step by step and validates
 * it in {@link #build()}, so an invalid or half-initialised order can never exist.
 */
public class OrderBuilder {

    private OrderType type;
    private int tableNumber;
    private String customerName;
    private final List<MenuItem> items = new ArrayList<>();
    private String note;

    /** Makes this a dine-in order for the given table. */
    public OrderBuilder forTable(int tableNumber) {
        this.type = OrderType.DINE_IN;
        this.tableNumber = tableNumber;
        this.customerName = null;
        return this;
    }

    /** Makes this a takeaway order for the given customer. */
    public OrderBuilder takeaway(String customerName) {
        this.type = OrderType.TAKEAWAY;
        this.customerName = customerName;
        this.tableNumber = 0;
        return this;
    }

    public OrderBuilder addItem(MenuItem item) {
        items.add(Objects.requireNonNull(item, "Menu item must not be null"));
        return this;
    }

    public OrderBuilder withNote(String note) {
        this.note = (note == null || note.isBlank()) ? null : note.trim();
        return this;
    }

    /**
     * Validates the collected data and creates the order.
     *
     * @throws IllegalStateException if the order type is missing, there are no items,
     *         a dine-in order has no valid table number or a takeaway order has no name
     */
    public Order build() {
        if (type == null) {
            throw new IllegalStateException("Order type not set: choose dine-in (table) or takeaway (name).");
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("An order must contain at least one item.");
        }
        if (type == OrderType.DINE_IN && tableNumber <= 0) {
            throw new IllegalStateException("Dine-in orders need a table number greater than 0.");
        }
        if (type == OrderType.TAKEAWAY && (customerName == null || customerName.isBlank())) {
            throw new IllegalStateException("Takeaway orders need a customer name.");
        }
        String name = customerName == null ? null : customerName.trim();
        return new Order(type, tableNumber, name, items, note);
    }
}

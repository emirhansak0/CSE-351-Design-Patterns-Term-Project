package com.restaurant.menu.addon;

import com.restaurant.menu.MenuItem;

import java.util.Objects;

/**
 * Decorator in the Decorator pattern: an add-on that wraps another {@link MenuItem}
 * and is itself a {@link MenuItem}, so add-ons can be stacked in any combination.
 */
public abstract class AddOnDecorator implements MenuItem {

    private final MenuItem wrapped;

    protected AddOnDecorator(MenuItem wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped, "Wrapped menu item must not be null");
    }

    /** @return the menu item this add-on decorates */
    protected MenuItem getWrapped() {
        return wrapped;
    }
}

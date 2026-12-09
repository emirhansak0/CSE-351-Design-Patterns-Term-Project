package com.restaurant.menu;

import java.math.BigDecimal;

/**
 * Component in the Decorator pattern: anything that can be ordered,
 * either a plain menu item or a menu item wrapped with add-ons.
 */
public interface MenuItem {

    /** @return human-readable description, including any add-ons */
    String getDescription();

    /** @return total price of this item, including any add-ons */
    BigDecimal getPrice();
}

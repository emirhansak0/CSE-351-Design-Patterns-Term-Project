package com.restaurant.menu;

import java.math.BigDecimal;

/** ConcreteComponent in the Decorator pattern: a plain margherita pizza. */
public class Pizza implements MenuItem {

    private static final String DESCRIPTION = "Pizza";
    private static final BigDecimal PRICE = new BigDecimal("10.00");

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public BigDecimal getPrice() {
        return PRICE;
    }
}

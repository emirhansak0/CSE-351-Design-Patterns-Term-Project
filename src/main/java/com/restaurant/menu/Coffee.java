package com.restaurant.menu;

import java.math.BigDecimal;

/** ConcreteComponent in the Decorator pattern: a regular cup of coffee. */
public class Coffee implements MenuItem {

    private static final String DESCRIPTION = "Coffee";
    private static final BigDecimal PRICE = new BigDecimal("3.00");

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public BigDecimal getPrice() {
        return PRICE;
    }
}

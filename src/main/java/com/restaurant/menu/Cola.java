package com.restaurant.menu;

import java.math.BigDecimal;

/** ConcreteComponent in the Decorator pattern: a regular cola. */
public class Cola implements MenuItem {

    private static final String DESCRIPTION = "Cola";
    private static final BigDecimal PRICE = new BigDecimal("2.00");

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public BigDecimal getPrice() {
        return PRICE;
    }
}

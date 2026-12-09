package com.restaurant.menu;

import java.math.BigDecimal;

/** ConcreteComponent in the Decorator pattern: a plain beef burger. */
public class Burger implements MenuItem {

    private static final String DESCRIPTION = "Burger";
    private static final BigDecimal PRICE = new BigDecimal("8.50");

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public BigDecimal getPrice() {
        return PRICE;
    }
}

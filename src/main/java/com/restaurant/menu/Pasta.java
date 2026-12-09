package com.restaurant.menu;

import java.math.BigDecimal;

/** ConcreteComponent in the Decorator pattern: a plain pasta dish. */
public class Pasta implements MenuItem {

    private static final String DESCRIPTION = "Pasta";
    private static final BigDecimal PRICE = new BigDecimal("9.00");

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public BigDecimal getPrice() {
        return PRICE;
    }
}

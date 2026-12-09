package com.restaurant.menu.addon;

import com.restaurant.menu.MenuItem;

import java.math.BigDecimal;

/** ConcreteDecorator in the Decorator pattern: adds extra cheese to the wrapped item. */
public class ExtraCheese extends AddOnDecorator {

    private static final String LABEL = "Extra Cheese";
    private static final BigDecimal EXTRA_PRICE = new BigDecimal("1.00");

    public ExtraCheese(MenuItem wrapped) {
        super(wrapped);
    }

    @Override
    public String getDescription() {
        return getWrapped().getDescription() + " + " + LABEL;
    }

    @Override
    public BigDecimal getPrice() {
        return getWrapped().getPrice().add(EXTRA_PRICE);
    }
}

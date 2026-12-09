package com.restaurant.menu.addon;

import com.restaurant.menu.MenuItem;

import java.math.BigDecimal;

/** ConcreteDecorator in the Decorator pattern: upgrades the wrapped item to a large portion. */
public class LargeSize extends AddOnDecorator {

    private static final String LABEL = "Large Size";
    private static final BigDecimal EXTRA_PRICE = new BigDecimal("1.25");

    public LargeSize(MenuItem wrapped) {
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

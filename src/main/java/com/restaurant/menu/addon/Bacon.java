package com.restaurant.menu.addon;

import com.restaurant.menu.MenuItem;

import java.math.BigDecimal;

/** ConcreteDecorator in the Decorator pattern: adds bacon to the wrapped item. */
public class Bacon extends AddOnDecorator {

    private static final String LABEL = "Bacon";
    private static final BigDecimal EXTRA_PRICE = new BigDecimal("1.50");

    public Bacon(MenuItem wrapped) {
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

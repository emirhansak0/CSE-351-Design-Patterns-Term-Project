package com.restaurant.menu;

import com.restaurant.menu.addon.Bacon;
import com.restaurant.menu.addon.ExtraCheese;
import com.restaurant.menu.addon.ExtraSauce;
import com.restaurant.menu.addon.LargeSize;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DecoratorTest {

    @Test
    void plainItemHasBasePrice() {
        MenuItem burger = new Burger();
        assertEquals("Burger", burger.getDescription());
        assertEquals(new BigDecimal("8.50"), burger.getPrice());
    }

    @Test
    void burgerWithCheeseAndBaconAddsPricesAndDescriptions() {
        MenuItem item = new Bacon(new ExtraCheese(new Burger()));
        assertEquals("Burger + Extra Cheese + Bacon", item.getDescription());
        assertEquals(new BigDecimal("11.00"), item.getPrice()); // 8.50 + 1.00 + 1.50
    }

    @Test
    void sameAddOnCanBeStackedTwice() {
        MenuItem item = new ExtraSauce(new ExtraSauce(new Pasta()));
        assertEquals("Pasta + Extra Sauce + Extra Sauce", item.getDescription());
        assertEquals(new BigDecimal("10.00"), item.getPrice()); // 9.00 + 0.50 + 0.50
    }

    @Test
    void largeColaCostsMore() {
        MenuItem item = new LargeSize(new Cola());
        assertEquals("Cola + Large Size", item.getDescription());
        assertEquals(new BigDecimal("3.25"), item.getPrice()); // 2.00 + 1.25
    }

    @Test
    void decoratorRejectsNullItem() {
        assertThrows(NullPointerException.class, () -> new Bacon(null));
    }
}

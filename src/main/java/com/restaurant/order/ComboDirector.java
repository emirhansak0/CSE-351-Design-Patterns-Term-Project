package com.restaurant.order;

import com.restaurant.menu.Burger;
import com.restaurant.menu.Coffee;
import com.restaurant.menu.Cola;
import com.restaurant.menu.Pasta;
import com.restaurant.menu.Pizza;
import com.restaurant.menu.addon.ExtraCheese;
import com.restaurant.menu.addon.ExtraSauce;
import com.restaurant.menu.addon.LargeSize;

/**
 * Director in the Builder pattern: knows the construction steps for preset combo menus
 * and drives an {@link OrderBuilder} through them. The caller still chooses the order
 * type (table or takeaway) and calls {@link OrderBuilder#build()}.
 */
public class ComboDirector {

    /** Student Combo: cheeseburger and a cola. */
    public OrderBuilder buildStudentCombo(OrderBuilder builder) {
        return builder
                .addItem(new ExtraCheese(new Burger()))
                .addItem(new Cola());
    }

    /** Family Combo: large pizza, pasta with extra sauce, two colas and a coffee. */
    public OrderBuilder buildFamilyCombo(OrderBuilder builder) {
        return builder
                .addItem(new LargeSize(new Pizza()))
                .addItem(new ExtraSauce(new Pasta()))
                .addItem(new Cola())
                .addItem(new Cola())
                .addItem(new Coffee());
    }
}

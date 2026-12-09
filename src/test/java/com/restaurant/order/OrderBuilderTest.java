package com.restaurant.order;

import com.restaurant.menu.Burger;
import com.restaurant.menu.Cola;
import com.restaurant.order.state.PlacedState;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderBuilderTest {

    @Test
    void orderWithoutItemsIsRejected() {
        OrderBuilder builder = new OrderBuilder().forTable(5);
        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void orderWithoutTypeIsRejected() {
        OrderBuilder builder = new OrderBuilder().addItem(new Burger());
        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void dineInWithoutValidTableIsRejected() {
        OrderBuilder builder = new OrderBuilder().forTable(0).addItem(new Burger());
        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void takeawayWithoutNameIsRejected() {
        OrderBuilder builder = new OrderBuilder().takeaway("   ").addItem(new Burger());
        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void validDineInOrderIsBuilt() {
        Order order = new OrderBuilder()
                .forTable(5)
                .addItem(new Burger())
                .addItem(new Cola())
                .withNote("No onions")
                .build();

        assertEquals(OrderType.DINE_IN, order.getType());
        assertEquals(5, order.getTableNumber());
        assertNull(order.getCustomerName());
        assertEquals(2, order.getItems().size());
        assertEquals("No onions", order.getNote());
        assertEquals(new BigDecimal("10.50"), order.getTotal());
        assertInstanceOf(PlacedState.class, order.getState());
    }

    @Test
    void validTakeawayOrderIsBuilt() {
        Order order = new OrderBuilder().takeaway("Ali").addItem(new Cola()).build();
        assertEquals(OrderType.TAKEAWAY, order.getType());
        assertEquals("Ali", order.getCustomerName());
        assertEquals("Takeaway (Ali)", order.getLabel());
    }

    @Test
    void itemsOfBuiltOrderCannotBeModified() {
        Order order = new OrderBuilder().forTable(1).addItem(new Cola()).build();
        assertThrows(UnsupportedOperationException.class, () -> order.getItems().add(new Burger()));
    }

    @Test
    void comboDirectorAddsPresetItems() {
        ComboDirector director = new ComboDirector();
        Order student = director.buildStudentCombo(new OrderBuilder().takeaway("Ali")).build();
        Order family = director.buildFamilyCombo(new OrderBuilder().forTable(3)).build();

        assertEquals(2, student.getItems().size());
        assertEquals(new BigDecimal("11.50"), student.getTotal()); // 9.50 cheeseburger + 2.00 cola
        assertEquals(5, family.getItems().size());
    }
}

package com.restaurant.cli;

import com.restaurant.command.CancelOrderCommand;
import com.restaurant.command.Command;
import com.restaurant.command.DeliverOrderCommand;
import com.restaurant.command.PlaceOrderCommand;
import com.restaurant.command.WaiterTerminal;
import com.restaurant.kitchen.Kitchen;
import com.restaurant.menu.Burger;
import com.restaurant.menu.Cola;
import com.restaurant.menu.MenuItem;
import com.restaurant.menu.addon.Bacon;
import com.restaurant.menu.addon.ExtraCheese;
import com.restaurant.menu.addon.LargeSize;
import com.restaurant.observer.CustomerStatusBoard;
import com.restaurant.observer.KitchenDisplay;
import com.restaurant.observer.WaiterNotifier;
import com.restaurant.order.ComboDirector;
import com.restaurant.order.Order;
import com.restaurant.order.OrderBuilder;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/**
 * Client in the Command pattern: creates and executes commands for the scripted demo.
 * Scripted end-to-end walkthrough of all five patterns, used for the video demo
 * ({@code java -jar target/restaurant.jar --demo}). Waits for Enter between steps.
 */
public final class DemoScenario {

    private static final int DEMO_TABLE = 5;
    private static final String DEMO_CUSTOMER = "Ali";

    private final Scanner in;
    private final PrintStream out;
    private final Kitchen kitchen = new Kitchen();
    private final WaiterTerminal waiterTerminal = new WaiterTerminal();

    private MenuItem burger;
    private MenuItem largeCola;
    private Order dineIn;
    private Order takeaway;

    public DemoScenario(Scanner in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    public void run() {
        out.println("##### Restaurant Ordering & Kitchen Management - DEMO #####");
        pause();
        stepDecorator();
        stepBuilder();
        stepCommandUndo();
        stepKitchenStartsAndCancelRejected();
        stepDeliver();
        stepCancelWhilePlaced();
        header("DEMO COMPLETE");
        out.println("Final orders:");
        out.println("  " + dineIn);
        out.println("  " + takeaway);
        out.println("Command history (most recent first): " + waiterTerminal.getHistory());
    }

    private void stepDecorator() {
        header("STEP 1: Decorator pattern (item customisation)");
        burger = new Bacon(new ExtraCheese(new Burger()));
        largeCola = new LargeSize(new Cola());
        out.println("new Bacon(new ExtraCheese(new Burger()))");
        out.println("  -> " + App.format(burger));
        out.println("new LargeSize(new Cola())");
        out.println("  -> " + App.format(largeCola));
        pause();
    }

    private void stepBuilder() {
        header("STEP 2: Builder pattern (order creation + validation)");
        out.println("Trying to build an order with no items...");
        attempt(() -> new OrderBuilder().forTable(DEMO_TABLE).build());

        dineIn = new OrderBuilder()
                .forTable(DEMO_TABLE)
                .addItem(burger)
                .addItem(largeCola)
                .withNote("No onions please")
                .build();
        out.println("Built dine-in order: " + dineIn);
        dineIn.getItems().forEach(i -> out.println("   - " + App.format(i)));
        out.println("   note: " + dineIn.getNote());

        takeaway = new ComboDirector().buildStudentCombo(new OrderBuilder().takeaway(DEMO_CUSTOMER)).build();
        out.println("Built takeaway order via ComboDirector (Student Combo): " + takeaway);
        takeaway.getItems().forEach(i -> out.println("   - " + App.format(i)));

        for (Order order : List.of(dineIn, takeaway)) {
            order.attach(new KitchenDisplay(out));
            order.attach(new WaiterNotifier(out));
            order.attach(new CustomerStatusBoard(out));
        }
        out.println("Attached observers: KitchenDisplay, WaiterNotifier, CustomerStatusBoard");
        pause();
    }

    private void stepCommandUndo() {
        header("STEP 3: Command pattern (place -> undo -> place again)");
        run(new PlaceOrderCommand(dineIn, kitchen));
        showQueue();
        out.println("Waiter undoes the last action...");
        attempt(() -> out.println("Undone: " + waiterTerminal.undoLast()));
        showQueue();
        run(new PlaceOrderCommand(dineIn, kitchen));
        showQueue();
        pause();
    }

    private void stepKitchenStartsAndCancelRejected() {
        header("STEP 4: State + Observer (kitchen starts, observers notified)");
        out.println("Kitchen starts the next order:");
        kitchen.startNext();
        out.println("Waiter tries to cancel order #" + dineIn.getId() + " while it is PREPARING...");
        run(new CancelOrderCommand(dineIn, kitchen));
        out.println("Waiter tries to undo placing it...");
        attempt(() -> out.println("Undone: " + waiterTerminal.undoLast()));
        pause();
    }

    private void stepDeliver() {
        header("STEP 5: Invalid transition rejected, then READY -> DELIVERED");
        out.println("Waiter tries to deliver order #" + dineIn.getId() + " before it is READY...");
        run(new DeliverOrderCommand(dineIn));
        out.println("Kitchen marks it ready:");
        kitchen.markReady(dineIn.getId());
        out.println("Waiter delivers it:");
        run(new DeliverOrderCommand(dineIn));
        pause();
    }

    private void stepCancelWhilePlaced() {
        header("STEP 6: Cancelling a takeaway order while PLACED (allowed)");
        run(new PlaceOrderCommand(takeaway, kitchen));
        showQueue();
        run(new CancelOrderCommand(takeaway, kitchen));
        showQueue();
        pause();
    }

    // ---------- helpers ----------

    private void run(Command command) {
        attempt(() -> {
            waiterTerminal.executeCommand(command);
            out.println("OK: " + command);
        });
    }

    private void attempt(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            out.println("REJECTED: " + e.getMessage());
        }
    }

    private void showQueue() {
        List<Order> queue = kitchen.getQueue();
        out.println("Kitchen queue: " + (queue.isEmpty() ? "(empty)"
                : queue.stream().map(o -> "#" + o.getId()).toList()));
    }

    private void header(String title) {
        out.println();
        out.println("=== " + title + " ===");
    }

    private void pause() {
        out.print("[Press Enter to continue]");
        out.flush();
        if (in.hasNextLine()) {
            in.nextLine();
        } else {
            out.println();
        }
    }
}

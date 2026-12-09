package com.restaurant.cli;

import com.restaurant.command.CancelOrderCommand;
import com.restaurant.command.Command;
import com.restaurant.command.DeliverOrderCommand;
import com.restaurant.command.PlaceOrderCommand;
import com.restaurant.command.WaiterTerminal;
import com.restaurant.kitchen.Kitchen;
import com.restaurant.menu.Burger;
import com.restaurant.menu.Coffee;
import com.restaurant.menu.Cola;
import com.restaurant.menu.MenuItem;
import com.restaurant.menu.Pasta;
import com.restaurant.menu.Pizza;
import com.restaurant.menu.addon.Bacon;
import com.restaurant.menu.addon.ExtraCheese;
import com.restaurant.menu.addon.ExtraSauce;
import com.restaurant.menu.addon.LargeSize;
import com.restaurant.observer.CustomerStatusBoard;
import com.restaurant.observer.KitchenDisplay;
import com.restaurant.observer.OrderObserver;
import com.restaurant.observer.WaiterNotifier;
import com.restaurant.order.ComboDirector;
import com.restaurant.order.Order;
import com.restaurant.order.OrderBuilder;
import com.restaurant.order.state.PlacedState;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Predicate;

/**
 * Client in the Command pattern and entry point of the CLI. Offers a Waiter terminal and
 * a Kitchen terminal; with {@code --demo} it runs the scripted {@link DemoScenario}.
 */
public final class App {

    private static final String DEMO_FLAG = "--demo";
    private static final String CURRENCY = "$";
    private static final String BACK = "0";

    private final Scanner in;
    private final PrintStream out;
    private final Kitchen kitchen = new Kitchen();
    private final WaiterTerminal waiterTerminal = new WaiterTerminal();
    private final ComboDirector comboDirector = new ComboDirector();
    private final Map<Integer, Order> orders = new LinkedHashMap<>();
    private final List<OrderObserver> observers;

    public App(Scanner in, PrintStream out) {
        this.in = in;
        this.out = out;
        this.observers = List.of(new KitchenDisplay(out), new WaiterNotifier(out), new CustomerStatusBoard(out));
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (Arrays.asList(args).contains(DEMO_FLAG)) {
            new DemoScenario(scanner, System.out).run();
        } else {
            new App(scanner, System.out).run();
        }
    }

    /** Runs the interactive main menu until the user exits or input ends. */
    public void run() {
        out.println("=== Restaurant Ordering & Kitchen Management ===");
        try {
            boolean running = true;
            while (running) {
                out.println();
                out.println("Main menu: 1) Waiter terminal  2) Kitchen terminal  0) Exit");
                switch (readLine("> ")) {
                    case "1" -> waiterMenu();
                    case "2" -> kitchenMenu();
                    case BACK -> running = false;
                    default -> out.println("! Unknown option.");
                }
            }
        } catch (EndOfInputException e) {
            out.println();
        }
        out.println("Goodbye!");
    }

    // ===================== Waiter terminal =====================

    private void waiterMenu() {
        while (true) {
            out.println();
            out.println("--- Waiter terminal ---");
            out.println("1) View menu        2) Create order      3) Place order (send to kitchen)");
            out.println("4) Undo last action 5) Cancel order      6) Deliver order");
            out.println("7) List orders      8) Command history   0) Back");
            String choice = readLine("waiter> ");
            if (BACK.equals(choice)) {
                return;
            }
            safely(() -> handleWaiterChoice(choice));
        }
    }

    private void handleWaiterChoice(String choice) {
        switch (choice) {
            case "1" -> printMenu();
            case "2" -> createOrder();
            case "3" -> selectOrder("Order to place", this::isWaitingToBePlaced)
                    .ifPresent(o -> runCommand(new PlaceOrderCommand(o, kitchen)));
            case "4" -> out.println("Undone: " + waiterTerminal.undoLast());
            case "5" -> selectOrder("Order to cancel", o -> true)
                    .ifPresent(o -> runCommand(new CancelOrderCommand(o, kitchen)));
            case "6" -> selectOrder("Order to deliver", o -> true)
                    .ifPresent(o -> runCommand(new DeliverOrderCommand(o)));
            case "7" -> listOrders();
            case "8" -> printHistory();
            default -> out.println("! Unknown option.");
        }
    }

    private void printMenu() {
        out.println("Menu:");
        List<MenuItem> bases = List.of(new Burger(), new Pizza(), new Pasta(), new Coffee(), new Cola());
        for (int i = 0; i < bases.size(); i++) {
            out.println("  " + (i + 1) + ") " + format(bases.get(i)));
        }
        out.println("Add-ons (example on a burger):");
        MenuItem base = new Burger();
        for (MenuItem example : List.of(new ExtraCheese(base), new Bacon(base), new ExtraSauce(base), new LargeSize(base))) {
            out.println("  - " + format(example));
        }
        out.println("Combos: Student Combo, Family Combo (available when creating an order)");
    }

    private void createOrder() {
        OrderBuilder builder = new OrderBuilder();
        String type = readLine("Order type: 1) Dine-in  2) Takeaway > ");
        switch (type) {
            case "1" -> builder.forTable(readInt("Table number: "));
            case "2" -> builder.takeaway(readLine("Customer name: "));
            default -> {
                out.println("! Unknown order type, order discarded.");
                return;
            }
        }

        boolean adding = true;
        while (adding) {
            String choice = readLine("Add: 1) Custom item  2) Student Combo  3) Family Combo  0) Done > ");
            switch (choice) {
                case "1" -> buildCustomItem().ifPresent(item -> {
                    builder.addItem(item);
                    out.println("Added: " + format(item));
                });
                case "2" -> {
                    comboDirector.buildStudentCombo(builder);
                    out.println("Added: Student Combo");
                }
                case "3" -> {
                    comboDirector.buildFamilyCombo(builder);
                    out.println("Added: Family Combo");
                }
                case BACK -> adding = false;
                default -> out.println("! Unknown option.");
            }
        }
        builder.withNote(readLine("Note (Enter for none): "));

        Order order = builder.build(); // validation errors are reported by safely(...)
        observers.forEach(order::attach);
        orders.put(order.getId(), order);
        out.println("Created " + order);
        order.getItems().forEach(item -> out.println("   - " + format(item)));

        if ("y".equalsIgnoreCase(readLine("Send to kitchen now? (y/n) "))) {
            runCommand(new PlaceOrderCommand(order, kitchen));
        }
    }

    private Optional<MenuItem> buildCustomItem() {
        String base = readLine("Item: 1) Burger  2) Pizza  3) Pasta  4) Coffee  5) Cola > ");
        MenuItem item = switch (base) {
            case "1" -> new Burger();
            case "2" -> new Pizza();
            case "3" -> new Pasta();
            case "4" -> new Coffee();
            case "5" -> new Cola();
            default -> null;
        };
        if (item == null) {
            out.println("! Unknown item.");
            return Optional.empty();
        }
        while (true) {
            out.println("Current: " + format(item));
            String addOn = readLine("Add-on: 1) Extra Cheese  2) Bacon  3) Extra Sauce  4) Large Size  0) Done > ");
            switch (addOn) {
                case "1" -> item = new ExtraCheese(item);
                case "2" -> item = new Bacon(item);
                case "3" -> item = new ExtraSauce(item);
                case "4" -> item = new LargeSize(item);
                case BACK -> {
                    return Optional.of(item);
                }
                default -> out.println("! Unknown add-on.");
            }
        }
    }

    private void listOrders() {
        if (orders.isEmpty()) {
            out.println("No orders yet.");
            return;
        }
        for (Order order : orders.values()) {
            String where = kitchen.isQueued(order) ? " (in kitchen queue)"
                    : isWaitingToBePlaced(order) ? " (not sent to kitchen)" : "";
            out.println(order + where);
        }
    }

    private void printHistory() {
        List<Command> history = waiterTerminal.getHistory();
        if (history.isEmpty()) {
            out.println("History is empty.");
            return;
        }
        out.println("Command history (most recent first):");
        history.forEach(c -> out.println("  " + c));
    }

    private boolean isWaitingToBePlaced(Order order) {
        return order.getState() instanceof PlacedState && !kitchen.isQueued(order);
    }

    private void runCommand(Command command) {
        waiterTerminal.executeCommand(command);
        out.println("Done: " + command);
    }

    // ===================== Kitchen terminal =====================

    private void kitchenMenu() {
        while (true) {
            out.println();
            out.println("--- Kitchen terminal ---");
            out.println("1) View queue  2) Start next order  3) Mark order ready  0) Back");
            String choice = readLine("kitchen> ");
            switch (choice) {
                case "1" -> printKitchen();
                case "2" -> safely(() -> out.println("Started " + kitchen.startNext()));
                case "3" -> safely(() -> out.println("Ready: " + kitchen.markReady(readInt("Order id: "))));
                case BACK -> {
                    return;
                }
                default -> out.println("! Unknown option.");
            }
        }
    }

    private void printKitchen() {
        out.println("Waiting queue (next first):");
        printOrders(kitchen.getQueue());
        out.println("Being prepared:");
        printOrders(kitchen.getInProgress());
    }

    private void printOrders(List<Order> list) {
        if (list.isEmpty()) {
            out.println("  (none)");
        }
        for (Order order : list) {
            out.println("  " + order);
            order.getItems().forEach(item -> out.println("     - " + item.getDescription()));
            if (order.getNote() != null) {
                out.println("     note: " + order.getNote());
            }
        }
    }

    // ===================== Helpers =====================

    private Optional<Order> selectOrder(String prompt, Predicate<Order> filter) {
        List<Order> candidates = new ArrayList<>();
        orders.values().stream().filter(filter).forEach(candidates::add);
        if (candidates.isEmpty()) {
            out.println("No matching orders.");
            return Optional.empty();
        }
        candidates.forEach(o -> out.println("  " + o));
        int id = readInt(prompt + " (id): ");
        Order order = orders.get(id);
        if (order == null) {
            out.println("! No order with id " + id + ".");
            return Optional.empty();
        }
        return Optional.of(order);
    }

    /** Runs an action and turns any domain error into a friendly message instead of a crash. */
    private void safely(Runnable action) {
        try {
            action.run();
        } catch (EndOfInputException e) {
            throw e;
        } catch (RuntimeException e) {
            out.println("! " + e.getMessage());
        }
    }

    private String readLine(String prompt) {
        out.print(prompt);
        out.flush();
        if (!in.hasNextLine()) {
            throw new EndOfInputException();
        }
        return in.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                out.println("! Please enter a whole number.");
            }
        }
    }

    static String format(MenuItem item) {
        return item.getDescription() + "  " + CURRENCY + item.getPrice();
    }

    /** Signals that standard input was closed, so the CLI can exit cleanly. */
    private static final class EndOfInputException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}

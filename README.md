# Restaurant Ordering & Kitchen Management System

CSE 351 Design Patterns term project. This command-line app replaces paper tickets between waiters and the kitchen. Waiters build customised items and dine-in or takeaway orders and send them to a FIFO kitchen queue. They can undo, cancel and deliver orders. The kitchen moves orders through their lifecycle, and three displays are notified automatically on every status change.

Order lifecycle: `PLACED → PREPARING → READY → DELIVERED`. An order can be `CANCELLED` only while it is `PLACED`. Invalid transitions are rejected with a clear message.

## Design patterns

| Pattern   | Package                                       | Key classes |
|-----------|-----------------------------------------------|-------------|
| Decorator | `com.restaurant.menu`, `com.restaurant.menu.addon` | `MenuItem`, `Burger`, `Pizza`, `Pasta`, `Coffee`, `Cola`, `AddOnDecorator`, `ExtraCheese`, `Bacon`, `ExtraSauce`, `LargeSize` |
| Builder   | `com.restaurant.order`                        | `OrderBuilder` (Builder), `Order` (Product), `ComboDirector` (Director) |
| Command   | `com.restaurant.command`, `com.restaurant.kitchen` | `Command`, `PlaceOrderCommand`, `CancelOrderCommand`, `DeliverOrderCommand`, `WaiterTerminal` (Invoker), `Kitchen` (Receiver), `App` (Client) |
| State     | `com.restaurant.order.state`                  | `Order` (Context), `OrderState`, `PlacedState`, `PreparingState`, `ReadyState`, `DeliveredState`, `CancelledState` |
| Observer  | `com.restaurant.observer`                     | `Order` (Subject), `OrderObserver`, `KitchenDisplay`, `WaiterNotifier`, `CustomerStatusBoard` |

## Prerequisites

- JDK 17 or newer
- Apache Maven 3.8 or newer

## Build, run and test

```bash
mvn clean package                         # compile, run tests, build target/restaurant.jar
java -jar target/restaurant.jar           # interactive mode (Waiter / Kitchen terminals)
java -jar target/restaurant.jar --demo    # scripted walkthrough, press Enter between steps
mvn test                                  # run unit tests only
```

### Demo steps (`--demo`)
1. **Decorator:** Burger + Extra Cheese + Bacon and a large Cola, with description and price.
2. **Builder:** an empty order is rejected, then a dine-in order for table 5 and a Student Combo takeaway order from `ComboDirector` are built.
3. **Command:** place an order, undo, then place it again, showing the queue each time.
4. **State and Observer:** the kitchen starts the order and the observers print. Cancelling or undoing while PREPARING is rejected.
5. Delivering before READY is rejected. The kitchen marks the order ready, then it is delivered.
6. A takeaway order is cancelled while PLACED, which is allowed.

## Project structure

```
src/main/java/com/restaurant/
  menu/          MenuItem, Burger, Pizza, Pasta, Coffee, Cola            (Decorator: components)
  menu/addon/    AddOnDecorator, ExtraCheese, Bacon, ExtraSauce, LargeSize (Decorator: decorators)
  order/         Order, OrderType, OrderBuilder, ComboDirector             (Builder; State context; Observer subject)
  order/state/   OrderState, PlacedState, PreparingState, ReadyState,
                 DeliveredState, CancelledState                            (State)
  command/       Command, PlaceOrderCommand, CancelOrderCommand,
                 DeliverOrderCommand, WaiterTerminal                       (Command)
  kitchen/       Kitchen                                                   (Command: receiver)
  observer/      OrderObserver, KitchenDisplay, WaiterNotifier,
                 CustomerStatusBoard                                       (Observer)
  cli/           App, DemoScenario                                         (CLI, Command client)
src/test/java/com/restaurant/
  menu/DecoratorTest, order/OrderBuilderTest, order/OrderStateTest,
  command/CommandTest, observer/ObserverTest
```

## Documentation

The design documentation (UML class and sequence diagrams, pattern trade-offs, mapping table) is in [docs/CSE351_Design_Documentation.pdf](docs/CSE351_Design_Documentation.pdf).

## Notes

- All money values use `BigDecimal`. All data is kept in memory; there is no database.
- Only the CLI and the observers write to the console. Domain classes report errors by throwing exceptions, and the CLI shows them as friendly messages.

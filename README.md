# Restaurant Ordering & Kitchen Management System

![Java 17](https://img.shields.io/badge/Java-17-orange) ![Maven](https://img.shields.io/badge/build-Maven-blue) ![JUnit 5](https://img.shields.io/badge/tests-33%20passing-brightgreen) ![Patterns](https://img.shields.io/badge/GoF%20patterns-5-purple)

A command-line restaurant system built for **CSE 351 Design Patterns** (Akdeniz University, Fall 2026). It applies five Gang of Four patterns (**Decorator, Builder, Command, State and Observer**), each chosen for a specific problem in the domain.

| | |
|---|---|
| 🎥 **Video presentation** | https://youtu.be/7-kkx4nR1sw |
| 📄 **Design documentation** | [docs/CSE351_Design_Documentation.pdf](docs/CSE351_Design_Documentation.pdf) |
| 📐 **UML diagrams** | [docs/UML_Diagrams/](docs/UML_Diagrams/) |

**Team:** Emirhan Sak (20230808040) · Alperen Güneş (20210808014)

---

## The problem

In many small restaurants, orders go from waiter to kitchen on paper slips or by voice. Slips get lost, customisations like "extra cheese" are misread, and nobody can tell whether an order is waiting, cooking or ready.

This system replaces that hand-off:

- 🧑‍🍳 **Waiters** build customised items, create dine-in or takeaway orders, send them to the kitchen, **undo** their last action, cancel orders and deliver ready ones.
- 🍳 **The kitchen** works through a first-in-first-out queue, starts orders and marks them ready.
- 📺 **Three live displays** (kitchen screen, waiter notifier and customer status board) are updated automatically on every status change.

## Order lifecycle

```mermaid
stateDiagram-v2
    [*] --> PLACED
    PLACED --> PREPARING : kitchen starts
    PLACED --> CANCELLED : waiter cancels
    PREPARING --> READY : kitchen marks ready
    READY --> DELIVERED : waiter delivers
    DELIVERED --> [*]
    CANCELLED --> [*]
```

Invalid actions are **rejected with a clear message**, for example:

- cancelling an order the kitchen has already started
- delivering an order that is not READY
- undoing a "place order" after cooking has begun

## Design patterns

| Pattern | Problem it solves | Key classes | Package |
|---|---|---|---|
| **Decorator** | Any combination of add-ons without a subclass per combination | `MenuItem`, `Burger`…, `AddOnDecorator`, `ExtraCheese`, `Bacon`, `ExtraSauce`, `LargeSize` | `menu`, `menu.addon` |
| **Builder** | Step-by-step creation of always-valid orders; reusable combo recipes | `OrderBuilder`, `Order`, `ComboDirector` | `order` |
| **Command** | Waiter actions as objects that can be recorded and undone | `Command`, `PlaceOrderCommand`, `CancelOrderCommand`, `DeliverOrderCommand`, `WaiterTerminal`, `Kitchen` | `command`, `kitchen` |
| **State** | Behaviour that depends on the lifecycle stage; illegal transitions rejected | `OrderState`, `PlacedState`, `PreparingState`, `ReadyState`, `DeliveredState`, `CancelledState` | `order.state` |
| **Observer** | Keeping several displays in sync without coupling `Order` to them | `OrderObserver`, `KitchenDisplay`, `WaiterNotifier`, `CustomerStatusBoard` | `observer` |

The patterns work together around `Order`:

- **Decorator → Builder:** decorated items go into the builder like any other `MenuItem`.
- **Builder → State:** every order starts in `PlacedState`.
- **State constrains Command:** undo and delivery check the order's current state.
- **State triggers Observer:** every successful transition notifies all displays.

![Class diagram](docs/UML_Diagrams/class_diagram.png)

## Quick start

**Requirements:** JDK 17 or newer and Apache Maven 3.8 or newer.

```bash
git clone https://github.com/emirhansak0/CSE-351-Design-Patterns-Term-Project.git
cd CSE-351-Design-Patterns-Term-Project

mvn clean package                         # compile, run the tests and build target/restaurant.jar
java -jar target/restaurant.jar           # interactive mode (Waiter and Kitchen terminals)
java -jar target/restaurant.jar --demo    # scripted walkthrough of all five patterns
mvn test                                  # run the unit tests only
```

## Demo mode

`--demo` runs a scripted scenario and waits for **Enter** between steps:

| Step | Shows |
|---|---|
| 1 | **Decorator:** Burger + Extra Cheese + Bacon and a large Cola, each with its description and price |
| 2 | **Builder:** an empty order is rejected; a dine-in order and a Student Combo takeaway are built |
| 3 | **Command:** place → undo → place again, with the kitchen queue shown each time |
| 4 | **State + Observer:** the kitchen starts the order and all displays print; cancel and undo are rejected |
| 5 | Delivery before READY is rejected → mark ready → deliver |
| 6 | A takeaway order is cancelled while still PLACED (allowed) |

Sample output:

```text
=== STEP 4: State + Observer (kitchen starts, observers notified) ===
Kitchen starts the next order:
[KITCHEN DISPLAY] Order #1 (Table 5): PLACED -> PREPARING
[WAITER NOTIFIER] Order #1 is now PREPARING.
[CUSTOMER BOARD] Table 5, order #1: PREPARING
Waiter tries to cancel order #1 while it is PREPARING...
REJECTED: Order #1 cannot be cancelled: the kitchen is already preparing it.
Waiter tries to undo placing it...
REJECTED: Cannot undo placing order #1: it is already PREPARING.
```

## Menu

| Item | Price | | Add-on | Extra |
|---|---|---|---|---|
| Burger | $8.50 | | Extra Cheese | +$1.00 |
| Pizza | $10.00 | | Bacon | +$1.50 |
| Pasta | $9.00 | | Extra Sauce | +$0.50 |
| Coffee | $3.00 | | Large Size | +$1.25 |
| Cola | $2.00 | | | |

Add-ons can be stacked in any order and any number. **Combos:**

- **Student Combo:** cheeseburger and a cola.
- **Family Combo:** large pizza, pasta with extra sauce, two colas and a coffee.

## Testing

33 JUnit 5 tests, at least one test class per pattern:

| Test class | Tests | Covers |
|---|---|---|
| `DecoratorTest` | 5 | Prices and descriptions of single and stacked add-ons |
| `OrderBuilderTest` | 8 | Validation rules, valid dine-in, takeaway and combo orders |
| `OrderStateTest` | 6 | Full happy path, cancel rules, final states |
| `CommandTest` | 9 | Execute and undo, undo rejected after PREPARING, FIFO kitchen, delivery rules |
| `ObserverTest` | 5 | Correct from/to notifications, detach, no events on rejected transitions |

## Project structure

```
src/main/java/com/restaurant/
├── menu/            MenuItem, Burger, Pizza, Pasta, Coffee, Cola         ← Decorator (components)
│   └── addon/       AddOnDecorator, ExtraCheese, Bacon, ExtraSauce, LargeSize  ← Decorator (decorators)
├── order/           Order, OrderType, OrderBuilder, ComboDirector         ← Builder · State context · Observer subject
│   └── state/       OrderState + 5 concrete states                        ← State
├── command/         Command, 3 concrete commands, WaiterTerminal          ← Command
├── kitchen/         Kitchen (FIFO queue)                                  ← Command receiver
├── observer/        OrderObserver, KitchenDisplay, WaiterNotifier,
│                    CustomerStatusBoard                                   ← Observer
└── cli/             App (interactive CLI), DemoScenario (--demo)
src/test/java/com/restaurant/   one test class per pattern
docs/                design documentation (PDF) and UML diagrams (PNG)
```

## Implementation notes

- **Money:** all prices use `BigDecimal`, so totals are exact. All data is kept in memory.
- **Javadoc:** every pattern class names its pattern role in its Javadoc.
- **Errors:** domain classes throw exceptions and never print. The CLI shows errors as friendly messages and never crashes.
- **Undo:** a command whose `execute()` fails is never recorded. A rejected undo stays in the history instead of being silently dropped.

See the [design documentation](docs/CSE351_Design_Documentation.pdf) for trade-offs, alternatives considered, sequence diagrams and the pattern mapping table.

## AI tool usage

As declared in the design documentation, AI tools were used to support this project:

- **Claude:** planning, discussing the patterns, diagrams and the documentation draft.
- **Claude Code:** generating the implementation and the tests from the team's specification.

All code was reviewed, run and tested by the team.

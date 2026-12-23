# LLD Notes: Foundations, UML and Principles

## What is LLD?

### Definition
- **LLD (Low-Level Design)** is the detailed plan for the code of one part of a system.
- It decides:
  - **Classes** (blueprints for objects): what things exist
  - **Responsibilities**: what each class does
  - **Relationships**: how classes connect to each other
  - **Interfaces** (a contract that lists methods without code): which parts can be swapped later
- It is done **before writing code**.
- Its output is usually a **class diagram** (boxes and arrows showing classes and their links), not code.

### Example: building a house
- **HLD** is the site plan: how many floors, where the water tank goes, where the electricity comes in.
- **LLD** is the detailed floor plan of one floor:
  - Which rooms exist (kitchen, bedroom, bathroom) → **classes**
  - What each room is used for (kitchen only for cooking) → **responsibilities**
  - Which room connects to which (bedroom has an attached bathroom) → **relationships**
  - Standard switchboards and sockets, so any appliance can be plugged in later → **interfaces**
- Builders don't start laying bricks without a floor plan. Developers shouldn't start writing classes without an LLD.

### Goal of LLD
- **Maintainable:** easy to fix and update
- **Extensible** (able to grow): add new features without rewriting old code
- **Readable:** anyone on the team can understand where things are
- **Testable:** each class can be tested on its own
- **Reusable:** parts can be used again in other places

## HLD vs LLD

- **HLD (High-Level Design)** designs the **whole system**: services, databases, servers, how they talk to each other.
- **LLD** zooms into **one service** and designs its classes and methods.
- Analogy: **HLD is the city map. LLD is the floor plan of one building.**

| | HLD | LLD |
|---|---|---|
| Question | Which services, databases, queues? | Which classes, methods, interfaces? |
| Zoom level | Whole system | One service or module |
| Building blocks | Servers, databases, caches, APIs | Classes, objects, interfaces, methods |
| Diagram | Architecture diagram | Class diagram, sequence diagram |
| Focus | Scale, speed, availability | Clean code, easy changes |
| Example (Zomato) | Order service, payment service, Postgres, Redis | `Order`, `Restaurant`, `DeliveryPartner`, `PaymentMethod` classes |
| Interview round | System design | LLD / machine coding |

- Order in practice: **HLD first → LLD next → code last**.

## UML: Drawing a Class

**UML (Unified Modeling Language)** is the standard way to draw software designs.

### Class representation
A class is drawn as a box with **3 parts**:

```
┌──────────────────────────────┐
│            Order             │  ← class name
├──────────────────────────────┤
│ - id: String                 │  ← fields (data)
│ - amount: double             │
├──────────────────────────────┤
│ + placeOrder(): void         │  ← methods (actions)
│ + cancel(): void             │
└──────────────────────────────┘
```

- Field format: `visibility name: Type`
- Method format: `visibility name(params): ReturnType`

### Visibility symbols
**Visibility** (access modifier) means who can access a field or method.

| Symbol | Meaning | Who can access |
|---|---|---|
| `+` | public | Everyone |
| `-` | private | Only the class itself |
| `#` | protected | The class and its child classes |
| `~` | package | Classes in the same package |

- Fields are usually `-` (private). Methods other classes call are `+` (public).

### Special classes
- **Interface:** write `«interface»` above the name.
- **Abstract class** (a class that can't be created directly, only extended): name in *italics*.
- **Enum** (a fixed list of values): write `«enumeration»` above the name.

## UML: The 6 Relationships

| Relationship | Arrow | Meaning | Example |
|---|---|---|---|
| **Association** | `A ───────> B` solid line, open arrow | A uses B, stored as a field | `Order` → `Customer` |
| **Dependency** | `A - - - - -> B` dashed line, open arrow | A uses B briefly (method parameter) | `OrderService` ⇢ `Order` |
| **Inheritance** | `Child ──────▷ Parent` solid line, hollow triangle | "is a" (`extends`) | `Car` ▷ `Vehicle` |
| **Realization** | `Class - - - -▷ Interface` dashed line, hollow triangle | "implements an interface" | `UpiPayment` ⇢▷ `PaymentMethod` |
| **Aggregation** | `Whole ◇────── Part` hollow diamond | "has a", part can live alone | `Team` ◇ `Player` |
| **Composition** | `Whole ◆────── Part` filled diamond | "owns", part dies with the whole | `House` ◆ `Room` |

### Quick rules
- **Triangle = "is a"**, pointing at the parent or interface.
- **Diamond = "has a"**, sitting on the owner's side.
- **Solid line** = strong, long-term link. **Dashed line** = brief use or implementing an interface.
- **Aggregation vs composition test:** if the whole is deleted, does the part still exist?
  - Yes → aggregation. A player still exists if the team is dissolved.
  - No → composition. Rooms don't exist without the house.

### In code
```java
// Association: stored as a field
class Order { private Customer customer; }

// Dependency: used only inside a method
class OrderService { void print(Order order) { } }

// Inheritance
class Car extends Vehicle { }

// Realization
class UpiPayment implements PaymentMethod { }

// Aggregation: part comes from outside, lives independently
class Team {
    private List<Player> players;
    Team(List<Player> players) { this.players = players; }
}

// Composition: part is created and owned inside
class House {
    private List<Room> rooms = new ArrayList<>();
    House() { rooms.add(new Room("Kitchen")); }
}
```

### Multiplicity
**Multiplicity** shows how many objects are linked.

| Notation | Meaning |
|---|---|
| `1` | Exactly one |
| `0..1` | Zero or one (optional) |
| `*` | Many |
| `1..*` | One or more |

Example: `Customer 1 ──── * Order` means one customer has many orders.

## Scope of LLD

LLD is built on:
- **OOP basics** (Object-Oriented Programming): classes, objects, encapsulation, inheritance, polymorphism, abstraction
- **Design principles**: SOLID, DRY, KISS, YAGNI, composition over inheritance
- **UML diagrams**: class, sequence, use case, activity, state
- **Design patterns** (ready-made solutions to common design problems): Factory, Strategy, Singleton, Observer…
- **Practice problems**: parking lot, Splitwise, BookMyShow, chat app

### SOLID at a glance
SOLID is 5 rules for writing classes that are easy to change and extend.

| Letter | Principle | One line |
|---|---|---|
| S | Single Responsibility | One class, one job |
| O | Open/Closed | Add new code, don't edit old code |
| L | Liskov Substitution | Child works wherever parent works |
| I | Interface Segregation | Small interfaces, not one giant one |
| D | Dependency Inversion | Depend on interfaces, inject the implementation |

## S: Single Responsibility Principle

- **Definition:** a class should have **only one job**, so it has only one reason to change.
- **Real world:** in a restaurant, the chef cooks, the cashier bills, the waiter serves. If the billing system changes, only the cashier needs training, not the chef.

```java
// ❌ Bad: one class does 3 jobs
class Invoice {
    double calculateTotal() { ... }
    void saveToDatabase() { ... }
    void sendEmail() { ... }
}

// ✅ Good: one job each
class Invoice           { double calculateTotal() { ... } }
class InvoiceRepository { void save(Invoice invoice) { ... } }
class EmailService      { void send(Invoice invoice) { ... } }
```

- **Test:** if you need the word "and" to describe a class, it's doing too much.

## O: Open/Closed Principle

- **Definition:** a class should be **open for extension** (adding new behaviour) but **closed for modification** (no editing of working code).
- **Real world:** a phone gets new features by installing apps. You don't open the phone and rewire it.

```java
// ❌ Bad: every new payment type means editing this method
class Checkout {
    void pay(String type, double amount) {
        if (type.equals("UPI"))       { /* UPI logic */ }
        else if (type.equals("CARD")) { /* card logic */ }
        // adding Wallet means editing again
    }
}

// ✅ Good: new payment type = new class, nothing old is edited
interface PaymentMethod { void pay(double amount); }

class UpiPayment    implements PaymentMethod { public void pay(double a) { ... } }
class CardPayment   implements PaymentMethod { public void pay(double a) { ... } }
class WalletPayment implements PaymentMethod { public void pay(double a) { ... } } // new

class Checkout {
    void pay(PaymentMethod method, double amount) { method.pay(amount); }
}
```

## L: Liskov Substitution Principle

- **Definition:** a **child class must work anywhere its parent works**, without breaking anything. The child must keep the parent's promises.
- **Real world:** if your car's key breaks, any duplicate key from the company should start the car. A "key" that fits but doesn't turn breaks the promise.

```java
// ❌ Bad: Penguin breaks Bird's promise to fly
class Bird    { void fly() { ... } }
class Penguin extends Bird {
    void fly() { throw new UnsupportedOperationException(); }
}

// ✅ Good: only birds that can fly get fly()
class Bird { void eat() { ... } }
class FlyingBird extends Bird { void fly() { ... } }
class Sparrow extends FlyingBird { }
class Penguin extends Bird { }
```

- **Warning signs:** a child throws "not supported", or calling code needs `instanceof` checks to stay safe.

## I: Interface Segregation Principle

- **Definition:** **don't force a class to implement methods it doesn't use.** Split big interfaces into small, focused ones.
- **Real world:** a basic printer shouldn't have scan and fax buttons it can't use. Separate printer, scanner and fax features make sense.

```java
// ❌ Bad: one big interface
interface Machine {
    void print();
    void scan();
    void fax();
}
class BasicPrinter implements Machine {
    public void print() { ... }
    public void scan() { throw new UnsupportedOperationException(); }
    public void fax()  { throw new UnsupportedOperationException(); }
}

// ✅ Good: small interfaces
interface Printer { void print(); }
interface Scanner { void scan(); }
interface Fax     { void fax(); }

class BasicPrinter implements Printer { public void print() { ... } }
class OfficeMachine implements Printer, Scanner, Fax { ... }
```

## D: Dependency Inversion Principle

- **Definition:** high-level classes (main business logic) should **depend on interfaces, not on specific classes**. The specific class is passed in from outside (**dependency injection**).
- **Real world:** a wall socket works with any appliance: lamp, charger, laptop. The wall depends on the socket shape, not on one device. A lamp wired directly into the wall means breaking the wall to change it.

```java
// ❌ Bad: OrderService is stuck with email
class OrderService {
    private EmailNotifier notifier = new EmailNotifier();
    void placeOrder() { notifier.send("Order placed"); }
}

// ✅ Good: depends on an interface, implementation passed in
interface Notifier { void send(String message); }

class EmailNotifier implements Notifier { public void send(String m) { ... } }
class SmsNotifier   implements Notifier { public void send(String m) { ... } }

class OrderService {
    private final Notifier notifier;
    OrderService(Notifier notifier) { this.notifier = notifier; }
    void placeOrder() { notifier.send("Order placed"); }
}

new OrderService(new SmsNotifier()); // switch without editing OrderService
```

## DRY: Don't Repeat Yourself

- **Definition:** write each piece of logic **once**, and reuse it everywhere.
- **Real world:** a company keeps one official address on its website. If it's copied into 10 documents, changing it means updating all 10, and one will be missed.

```java
// ❌ Bad: GST calculation copied in two places
double foodTotal(double price) { return price + price * 0.05; }
double groceryTotal(double price) { return price + price * 0.05; }

// ✅ Good: written once
double withGst(double price) { return price + price * 0.05; }
```

## KISS: Keep It Simple, Stupid

- **Definition:** choose the **simplest solution that works**. Don't add complexity you don't need.
- **Real world:** a calculator app for adding two numbers doesn't need login, cloud sync and themes.

```java
// ❌ Bad: over-complicated
boolean isEven(int n) {
    return Integer.toBinaryString(n).endsWith("0") ? true : false;
}

// ✅ Good: simple and clear
boolean isEven(int n) { return n % 2 == 0; }
```

## YAGNI: You Aren't Gonna Need It

- **Definition:** **don't build features until they're actually needed.**
- **Real world:** don't build a 5-floor house for a family of 3 "just in case". Build what's needed and leave space to grow.

```java
// ❌ Bad: methods nobody asked for yet
class User {
    void login() { ... }
    void exportToPdf() { ... }       // not needed
    void translateProfile() { ... }  // not needed
}

// ✅ Good: only what's required now
class User {
    void login() { ... }
}
```

## Composition over Inheritance

- **Definition:** prefer **"has a"** (building a class from smaller parts) over **"is a"** (extending a parent) when features combine or change.
- **Real world:** a phone *has a* camera, *has a* speaker and *has a* GPS. It doesn't make sense to say a phone *is a* camera.

```java
// ❌ Bad: a subclass for every combination
class Car { }
class PetrolCar extends Car { }
class ElectricCar extends Car { }
class ElectricAutomaticCar extends ElectricCar { } // keeps growing

// ✅ Good: build from parts
interface Engine { void start(); }
class PetrolEngine   implements Engine { public void start() { ... } }
class ElectricEngine implements Engine { public void start() { ... } }

class Car {
    private final Engine engine; // Car has an Engine
    Car(Engine engine) { this.engine = engine; }
    void start() { engine.start(); }
}

new Car(new ElectricEngine()); // swap the engine, no new subclass
```

### Design principles at a glance

| Principle | One line |
|---|---|
| DRY | Write logic once, reuse it |
| KISS | Simplest solution that works |
| YAGNI | Don't build it until it's needed |
| Composition over inheritance | Build from parts ("has a") instead of long "is a" chains |

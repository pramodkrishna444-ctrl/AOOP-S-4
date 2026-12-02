# M4 – Case Studies: Failure as a First-Class Design Concern

**Course:** Advanced Object-Oriented Programming with Java (`25CS2205E`)  
**Module:** M4 – Failure as a First-Class Design Concern  
**Student:** M. Pramod (`2520030111`, SEC-4)  
**Focus Areas:** Software Design, SOLID Principles, Coupling, Cohesion, Dependency Inversion, Design Patterns, Functional Programming, Reflection, Annotations, Anti-patterns, and Refactoring.

---

## Table of Contents
1. [Case Study 1: Smart Navigation System – Measuring Blast Radius and Dependency Inversion](#case-study-1-smart-navigation-system--measuring-blast-radius-and-dependency-inversion)
2. [Case Study 2: E-Commerce Platform – SOLID Principles and Creational Design Patterns](#case-study-2-e-commerce-platform--solid-principles-and-creational-design-patterns)
3. [Case Study 3: Banking Application – Structural and Behavioural Design Patterns](#case-study-3-banking-application--structural-and-behavioural-design-patterns)
4. [Case Study 4: Smart Elevator Management System – State Machines, Events and Functional Programming](#case-study-4-smart-elevator-management-system--state-machines-events-and-functional-programming)
5. [Case Study 5: Hospital Infrastructure Management – Anti-patterns, Refactoring and Design Validation](#case-study-5-hospital-infrastructure-management--anti-patterns-refactoring-and-design-validation)

---

## Case Study 1: Smart Navigation System – Measuring Blast Radius and Dependency Inversion

**Source Code:** [`M4_CaseStudy1_SmartNavigation/`](./M4_CaseStudy1_SmartNavigation/src/m4navigation/)

### Q1. Change Blast Radius Analysis of `NavigationManager`

In the original monolithic `NavigationManager` (combining GPS serial/SDK communication, SQL persistence, route calculation, and delivery notifications), a single change (such as swapping the GPS provider or adding a routing algorithm) propagates across unrelated concerns:

| Measurable Parameter | Monolithic `NavigationManager` | Redesigned DIP Architecture |
| :--- | :--- | :--- |
| **1. Number of Affected Classes** | **6–8 classes** (NavigationManager + GPS driver + DB DAO + notification client + UI/API callers + brittle integration tests). | **1 class** (e.g., add a new `GpsPort` adapter or `RoutingAlgorithm` implementation; wire in Composition Root). |
| **2. Dependency Depth** | **Depth 4+** (`Controller -> NavigationManager -> ConcreteGpsSdk -> SerialPortLib` & `SqlDriver`). | **Depth 1–2** (`NavigationService -> GpsPort` interface; adapters sit at the outer boundary). |
| **3. Number of Dependent Modules** | **4 modules** coupled transitively (`domain`, `gps-hardware`, `sql-db`, `notifications`). | **1 module** per change (`infrastructure` adapter changes do not recompile `domain`). |
| **4. Estimated Modification Effort** | **High (12–16 dev hours)** due to editing shared code, resolving merge conflicts, and re-testing hardware/DB stacks. | **Low (1–2 dev hours)** because core domain tests run in milliseconds without touching hardware or DB. |

**How These Predict Cost of Change:** Larger blast radius increases regression probability, build/test turnaround time, and coordination overhead across teams—turning routine provider updates into risky cross-module rewrites.

---

### Q2. Coupling Types & Method-Field Cohesion Matrix

#### Coupling Types Observed in the Original System
- **Content / Internal Coupling:** `NavigationManager` reaches directly into GPS/fleet object internals (chaining getters).
- **External Coupling:** Core route logic directly imports vendor GPS SDK formats and SQL schemas.
- **Control Coupling:** Passing boolean/mode flags into `NavigationManager` to toggle between routing or notification behaviors.
- **Common/Global Coupling:** Shared static connection pools or singleton GPS managers.
- **Target State (Data & Stamp Coupling via Narrow Ports):** Modules exchange only minimal immutable value objects (`Coordinates`, `RoutePlan`).

#### Method-Field Relationship Matrix (Cohesion Illustration)
Before refactoring, `NavigationManager` exhibits **low cohesion** (two disjoint clusters of fields/methods inside one class, high LCOM):

| Method \ Field | `gpsPortHandle` | `gpsBaudRate` | `dbConnection` | `waypointCache` | `smsApiKey` |
| :--- | :---: | :---: | :---: | :---: | :---: |
| `readGpsFix()` | **X** | **X** | | | |
| `computeNearestRoute()` | | | | **X** | |
| `saveRouteToSql()` | | | **X** | **X** | |
| `sendArrivalSms()` | | | | | **X** |

Splitting into `NmeaGpsAdapter`, `NearestWaypointAlgorithm`, `SqlRouteRepositoryAdapter`, and `SmsNotificationAdapter` gives **high cohesion**—each class's methods operate on nearly 100% of its own fields.

---

### Q3. Dependency Inversion Principle (DIP), Ports & Adapters

All dependencies point **inward** toward [`m4navigation.domain`](./M4_CaseStudy1_SmartNavigation/src/m4navigation/domain/):
- **Domain Ports (Interfaces owned by Domain):** [`GpsPort`](./M4_CaseStudy1_SmartNavigation/src/m4navigation/domain/GpsPort.java), [`RouteRepositoryPort`](./M4_CaseStudy1_SmartNavigation/src/m4navigation/domain/RouteRepositoryPort.java), [`DeliveryNotificationPort`](./M4_CaseStudy1_SmartNavigation/src/m4navigation/domain/DeliveryNotificationPort.java), [`RoutingAlgorithm`](./M4_CaseStudy1_SmartNavigation/src/m4navigation/domain/RoutingAlgorithm.java).
- **Domain Service:** [`NavigationService`](./M4_CaseStudy1_SmartNavigation/src/m4navigation/domain/NavigationService.java) depends *only* on those domain ports.
- **Infrastructure Adapters (Outer Ring):** [`NmeaGpsAdapter`](./M4_CaseStudy1_SmartNavigation/src/m4navigation/infrastructure/NmeaGpsAdapter.java), [`SqlRouteRepositoryAdapter`](./M4_CaseStudy1_SmartNavigation/src/m4navigation/infrastructure/SqlRouteRepositoryAdapter.java), [`SmsNotificationAdapter`](./M4_CaseStudy1_SmartNavigation/src/m4navigation/infrastructure/SmsNotificationAdapter.java) depend *inward* on domain ports.

---

### Q4. Composition Root & The Delete-the-Infrastructure Test

- **Composition Root:** [`NavigationCompositionRoot`](./M4_CaseStudy1_SmartNavigation/src/m4navigation/app/NavigationCompositionRoot.java) is the single outer entry point that instantiates concrete adapters and injects them into `NavigationService`.
- **Delete-the-Infrastructure Test:** If you delete the entire `m4navigation.infrastructure` package, `m4navigation.domain` still compiles and executes completely! Verified in [`DeleteInfrastructureTest`](./M4_CaseStudy1_SmartNavigation/src/m4navigation/domain/DeleteInfrastructureTest.java), which compiles `m4navigation/domain/*.java` alone into `out-domain` and executes core routing with lightweight lambda fakes.

**Verified Run Output:**
```text
[PASS] Delete-the-Infrastructure test succeeded (distance=16.08 km, zero infra deps).
[SMS-GATEWAY] Vehicle TRUCK-09 route distance: 5.10 km
[COMPOSITION-ROOT] Planned 3 waypoints, total 5.10 km
```

---

### Q5. Applying the Law of Demeter (LoD)

- **Violation ("Train Wreck"):**
  ```java
  // High structural coupling: caller knows Fleet -> Vehicle -> GpsUnit -> Fix -> Coordinates
  double dist = navManager.getFleet().getVehicle(id).getGpsUnit().getLastFix().getCoords().distanceTo(dest);
  ```
- **Improved Design ("Tell, Don't Ask"):** In [`NavigationService`](./M4_CaseStudy1_SmartNavigation/src/m4navigation/domain/NavigationService.java), callers invoke `navigationService.remainingDistanceTo(vehicleId, destination)` or `navigationService.dispatchDeliveryRoute(vehicleId, stops)`, talking only to immediate friends (`GpsPort`, `RoutingAlgorithm`, `RouteRepositoryPort`, `DeliveryNotificationPort`).

---

## Case Study 2: E-Commerce Platform – SOLID Principles and Creational Design Patterns

**Source Code:** [`M4_CaseStudy2_EcommercePlatform/`](./M4_CaseStudy2_EcommercePlatform/src/m4ecommerce/)

### Q1. Design Autopsy of `OrderManager` & Using Commit History

- **SRP Violations:** `OrderManager` owns 5 distinct reasons to change: (1) product catalog creation, (2) payment processing, (3) discount calculation, (4) invoice generation, and (5) delivery scheduling.
- **OCP Violations:** Adding a new product category or payment gateway requires modifying `switch`/`if-else` chains inside `OrderManager`.
- **How Git Commit History Identifies Axes of Change:** Analyzing `git log --stat` reveals **co-change clusters** and **churn hotspots**: if `OrderManager` is edited in 80% of payment commits AND 75% of shipping commits AND 60% of tax commits, those independent churn streams prove separate axes of change that must be extracted into separate modules.

---

### Q2. LSP and ISP for Payment and Discount Modules

- **ISP:** [`PaymentMethod`](./M4_CaseStudy2_EcommercePlatform/src/m4ecommerce/PaymentMethod.java) exposes only `getMethodName()` and `pay(double)`, while [`RefundablePayment`](./M4_CaseStudy2_EcommercePlatform/src/m4ecommerce/RefundablePayment.java) segregates `refund(...)` so non-refundable methods (e.g., Cash-on-Delivery) are never forced to throw `UnsupportedOperationException`.
- **LSP:** [`DiscountPolicy`](./M4_CaseStudy2_EcommercePlatform/src/m4ecommerce/DiscountPolicy.java) guarantees `0 <= applyDiscount(subtotal) <= subtotal`, preventing negative totals or unexpected exceptions.
- **Why LSP & ISP Protect Callers:** Callers depend only on minimal promises they actually invoke (ISP) and can safely substitute any subtype without defensive `try/catch` or `instanceof` checks (LSP).

---

### Q3. Inheritance vs. Composition (3 Payment Methods × 4 Delivery Methods)

| Approach | Formula | Class Count (3 Payment × 4 Delivery) | Adding a 4th Payment Method |
| :--- | :--- | :--- | :--- |
| **Inheritance** | $P \times D$ | $3 \times 4 = \mathbf{12}$ concrete order subclasses | Must create **4** new subclasses |
| **Composition** | $P + D$ | $3 + 4 = \mathbf{7}$ independent strategies + `Order` | Create **1** class |

**Justification:** Payment and delivery are **orthogonal axes of variation**. Composition in [`Order`](./M4_CaseStudy2_EcommercePlatform/src/m4ecommerce/Order.java) achieves all **12 combinations** linearly ($O(P+D)$) without combinatorial subclass explosion.

---

### Q4. Creational Patterns Implemented & Applicability

1. **Factory Method ([`ProductCreator`](./M4_CaseStudy2_EcommercePlatform/src/m4ecommerce/ProductCreator.java)):** `PhysicalBookCreator` and `DigitalCourseCreator` encapsulate subclass-specific product construction while `publishToCatalog()` enforces shared pricing validation.
   - *Avoid when:* Product creation is a simple one-line constructor with zero shared validation or subclass variation.
2. **Abstract Factory ([`RegionalCommerceFactory`](./M4_CaseStudy2_EcommercePlatform/src/m4ecommerce/RegionalCommerceFactory.java)):** `IndiaCommerceFactory` (18% GST + INR invoice) and `EuCommerceFactory` (20% VAT + EUR invoice) guarantee compatible tax/invoice families.
   - *Avoid when:* Components do not need to match as a cohesive family or only one region exists.
3. **Builder ([`Order.Builder`](./M4_CaseStudy2_EcommercePlatform/src/m4ecommerce/Order.java)):** Enforces mandatory invariants (at least 1 item, non-blank address, payment + delivery set) and optional defaults (`DiscountPolicy`) before constructing an immutable `Order`.
   - *Avoid when:* A class has 2–3 required fields where a constructor or record suffices.

**Verified Run Output:**
```text
[PASS] M4 Case Study 2: Verified 3x4=12 composed combinations, Factory Method, Abstract Factory, and Builder!
```

---

### Q5. Evaluating Singleton, Prototype, Object Pool, and Dependency Injection

| Mechanism | Best Used For | Object Lifetime Control |
| :--- | :--- | :--- |
| **Dependency Injection (Preferred)** | Application services, repositories, factories | Managed cleanly by Composition Root (`singleton`, `scoped`, or `transient`). |
| **Object Pool** | Expensive reusable resources (DB connections, thread pools) | Borrow/return lifecycle with bounded capacity. |
| **Prototype** | Cloning complex pre-configured templates (e.g., default catalog presets) | Caller controls cloned instance lifetime. |
| **Singleton** | Almost always an anti-pattern for stateful services | Process-global static lifetime. |

**Four Major Costs of Singleton:**
1. **Global State:** Shared mutable state leaks across unrelated requests and threads.
2. **Hidden Dependencies:** Method signatures lie—callers cannot see that a class silently reaches into `OrderConfig.getInstance()`.
3. **Testing Difficulties:** Tests cannot easily isolate or mock singletons; state from Test A pollutes Test B.
4. **Lifecycle Management:** Unclear initialization order and no deterministic teardown/cleanup across environments.

---

## Case Study 3: Banking Application – Structural and Behavioural Design Patterns

**Source Code:** [`M4_CaseStudy3_BankingPatterns/`](./M4_CaseStudy3_BankingPatterns/src/m4banking/)

### Q1. Adapter Pattern for Incompatible Gateways

[`PaymentGatewayPort`](./M4_CaseStudy3_BankingPatterns/src/m4banking/PaymentGatewayPort.java) defines the bank's clean domain vocabulary (`charge(accountId, amount)` → `GatewayReceipt`).
- [`LegacyXmlGatewayAdapter`](./M4_CaseStudy3_BankingPatterns/src/m4banking/LegacyXmlGatewayAdapter.java) adapts `executeWire(String xmlPayload)`.
- [`ModernRestGatewayAdapter`](./M4_CaseStudy3_BankingPatterns/src/m4banking/ModernRestGatewayAdapter.java) adapts `chargeCents(String accountToken, long minorUnits)`.

**Protection:** Vendor API renames, XML-to-JSON migrations, or currency-unit changes remain quarantined inside the Adapter; zero domain services change.

---

### Q2. Decorator & Proxy Stack + Ordering Effects

Implemented in [`TransactionHandler`](./M4_CaseStudy3_BankingPatterns/src/m4banking/TransactionHandler.java):
- **Order Chosen:** `SecurityProtectionProxy -> RetryDecorator -> AuditLoggingDecorator -> CoreGatewayHandler`.
- **Why Order Matters:**
  - Placing `SecurityProtectionProxy` **outside** `RetryDecorator` rejects unauthorized tokens immediately without wasting retries or triggering false retry alerts.
  - Placing `AuditLoggingDecorator` **inside** `RetryDecorator` records every retry attempt (`ATTEMPT` -> transient failure -> `ATTEMPT` -> `SUCCESS` = 3 audit entries), whereas placing it **outside** `RetryDecorator` logs only the final logical transaction once.
- **Proxy vs. Facade:** A **Proxy** implements the *exact same interface* (`TransactionHandler`) as its target to control access, caching, or rate-limiting transparently; a **Facade** exposes a *new, simplified higher-level interface* over a complex multi-class subsystem.

---

### Q3. Composite, Flyweight, and Bridge Patterns

- **Composite ([`AccountHierarchy`](./M4_CaseStudy3_BankingPatterns/src/m4banking/AccountHierarchy.java)):** `AccountComponent` unifies `IndividualAccount` (leaf) and `AccountPortfolioGroup` (composite) so corporate/family portfolios compute `totalBalance()` recursively.
- **Flyweight (`PlanFlyweightFactory`):** Shares immutable `AccountPlanFlyweight` metadata (`tierCode`, `annualInterestRate`, `monthlyFee`) across thousands of accounts (`gold1.getPlan() == gold2.getPlan()`).
- **Bridge ([`NotificationBridge`](./M4_CaseStudy3_BankingPatterns/src/m4banking/NotificationBridge.java)):** Separates alert types (`UrgentFraudAlert`, summary alerts) from delivery channels (`SmsChannel`, `EmailChannel`), avoiding $A \times C$ subclasses.
- **When Composite Is Inappropriate:** Cyclic ownership graphs (shared joint-account DAGs causing infinite recursion), when leaves and groups have wildly different operations (violating ISP), or high-volume SQL reporting better handled by flat queries.

---

### Q4. Replacing Five Boolean Flags with an Explicit State Machine

Five independent Boolean flags (`isInitiated`, `isAuthorized`, `isSettled`, `isFailed`, `isReversed`) produce $2^5 = \mathbf{32}$ **possible combinations**, of which **27 are invalid/contradictory** (e.g., `isSettled && isFailed`, or all five `false`) and only **5 states** are valid: `INITIATED`, `AUTHORIZED`, `SETTLED`, `FAILED`, `REVERSED`.

**Complete Transition Table** (implemented in [`TransactionLifecycle`](./M4_CaseStudy3_BankingPatterns/src/m4banking/TransactionLifecycle.java)):

| Current State | `authorize()` | `settle()` | `fail()` | `reverse()` |
| :--- | :--- | :--- | :--- | :--- |
| `INITIATED` | → `AUTHORIZED` | *IllegalState* | → `FAILED` | *IllegalState* |
| `AUTHORIZED` | *IllegalState* | → `SETTLED` | → `FAILED` | *IllegalState* |
| `SETTLED` | *IllegalState* | *IllegalState* | *IllegalState* | → `REVERSED` |
| `FAILED` | *IllegalState* | *IllegalState* | *IllegalState* | *IllegalState* |
| `REVERSED` | *IllegalState* | *IllegalState* | *IllegalState* | *IllegalState* |

---

### Q5. Behavioural Pattern Selection & Justification

| Banking Task | Selected Pattern(s) | Justification |
| :--- | :--- | :--- |
| **Payment Validation** | **Chain of Responsibility** + **Strategy** | Chains independent fraud/KYC/balance checks with short-circuit rejection; Strategy swaps channel-specific validation rules. |
| **Transaction Notifications** | **Observer** | Broadcasts events to SMS, Email, and Push listeners without coupling core ledger commits to notification channels. |
| **Audit Logging** | **Decorator** + **Command** | Decorator wraps execution transparently; Command reifies operations into immutable audit records supporting replay/reconciliation. |
| **Dispute Processing** | **Template Method** / **Mediator** (+ **Visitor** for account audits) | Template Method standardizes multi-step chargeback workflow; Mediator coordinates card network, merchant, and ledger without direct cross-references. |

**Verified Run Output:**
```text
[PASS] M4 Case Study 3: All structural, behavioural, and state-machine tests passed!
```

---

## Case Study 4: Smart Elevator Management System – State Machines, Events and Functional Programming

**Source Code:** [`M4_CaseStudy4_SmartElevator/`](./M4_CaseStudy4_SmartElevator/src/m4elevator/)

### Q1. Boolean Flags Analysis ($2^4 = 16$) & Complete State-Transition Table

Four Boolean flags (`isMoving`, `isDoorOpen`, `isEmergency`, `isMaintenanceMode`) yield $2^4 = \mathbf{16}$ **combinations**, of which **10 are invalid** (such as `isMoving && isDoorOpen`, `isMoving && isEmergency`, `isMoving && isMaintenanceMode`, `isEmergency && isMaintenanceMode`) and **6 states** are valid ([`ElevatorState`](./M4_CaseStudy4_SmartElevator/src/m4elevator/ElevatorState.java)):
`IDLE_DOOR_CLOSED`, `IDLE_DOOR_OPEN`, `MOVING_UP`, `MOVING_DOWN`, `EMERGENCY_HALT`, `MAINTENANCE`.

| Current State | `MoveToFloor(f)` | `OpenDoors()` | `CloseDoors()` | `TriggerEmergency()` | `ResetFromEmergency()` | `SetMaintenance(true/false)` |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `IDLE_DOOR_CLOSED` | `MOVING_UP`/`DOWN` → arrives `IDLE_DOOR_CLOSED` | `IDLE_DOOR_OPEN` | `IDLE_DOOR_CLOSED` | `EMERGENCY_HALT` | *Illegal* | `true` → `MAINTENANCE` |
| `IDLE_DOOR_OPEN` | *Illegal* (safety!) | `IDLE_DOOR_OPEN` | `IDLE_DOOR_CLOSED` | `EMERGENCY_HALT` | *Illegal* | *Illegal* |
| `MOVING_UP` / `DOWN` | *Illegal* | *Illegal* | *Illegal* | `EMERGENCY_HALT` | *Illegal* | *Illegal* |
| `EMERGENCY_HALT` | *Illegal* | *Illegal* | *Illegal* | `EMERGENCY_HALT` | `IDLE_DOOR_CLOSED` | *Illegal* |
| `MAINTENANCE` | *Illegal* | *Illegal* | *Illegal* | `EMERGENCY_HALT` | *Illegal* | `false` → `IDLE_DOOR_CLOSED` |

---

### Q2. Strategy vs. Template Method vs. Sealed-Class Switch

Implemented using a sealed command hierarchy ([`ElevatorAction`](./M4_CaseStudy4_SmartElevator/src/m4elevator/ElevatorAction.java)) and exhaustive `switch` in [`ElevatorController`](./M4_CaseStudy4_SmartElevator/src/m4elevator/ElevatorController.java):

| Criterion | Strategy Pattern | Template Method | Sealed-Class `switch` |
| :--- | :--- | :--- | :--- |
| **Binding Time** | Runtime (swappable via setter/DI). | Compile-time (subclass inheritance). | Compile-time exhaustiveness on closed `permits` set, runtime dispatch on value. |
| **Variation Axes** | 1 behavior interface per axis; easy to compose many axes. | Single inheritance hierarchy (1 axis). | Closed set of variants (`ElevatorAction`), easy to add operations over variants. |
| **Maintainability** | High when adding new algorithms without modifying clients. | Moderate; fragile base-class risk. | Very high when variant set is fixed—compiler catches missing `case` branches immediately. |

---

### Q3. Observer-Based Event Bus & the Four Hidden Decisions

Implemented in [`ElevatorEventBus`](./M4_CaseStudy4_SmartElevator/src/m4elevator/ElevatorEventBus.java):
1. **Event Ownership:** Immutable `ElevatorEvent` record prevents subscribers from mutating shared event payloads.
2. **Delivery Guarantees & Isolation:** Wrapping each subscriber call in `try/catch` ensures a faulty display panel never prevents safety/alarm subscribers from receiving an emergency event.
3. **Ordering:** Synchronous iteration over `CopyOnWriteArrayList` preserves deterministic FIFO order per published event.
4. **Subscriber Lifecycle:** `subscribe(...)` returns an `AutoCloseable` handle so panels/modules unsubscribe cleanly without memory leaks.

---

### Q4. Command, Chain of Responsibility & Java Functional Interfaces

Implemented in [`RequestPipeline`](./M4_CaseStudy4_SmartElevator/src/m4elevator/RequestPipeline.java):
- **Command:** [`ElevatorAction`](./M4_CaseStudy4_SmartElevator/src/m4elevator/ElevatorAction.java) reifies requests (`MoveToFloor`, `OpenDoors`, `TriggerEmergency`) as immutable command records.
- **Chain of Responsibility:** `Maintenance/Emergency Gate -> Valid-Floor Gate -> Dispatch Step`.
- **Functional Interfaces:**
  - `Predicate<Integer>`: `floor -> floor >= 0 && floor <= 10` (validates floor bounds)
  - `Function<Integer, Integer>`: `floorsMoved -> floorsMoved * 2` (computes ETA seconds)
  - `Consumer<String>`: `log::add` (records dispatch/rejection messages)
  - `Supplier<String>`: `() -> "DISPATCH_DENIED"` (lazily supplies fallback banner only when rejected)

---

### Q5. Java Streams & `parallelStream()` Evaluation

Verified in [`ElevatorControlTest`](./M4_CaseStudy4_SmartElevator/src/m4elevator/ElevatorControlTest.java):
- **Laziness:** Intermediate operations (`filter`, `map`) do not execute until a terminal operation (`count`, `toList`) runs.
- **Single-Use Restriction:** Consuming a `Stream` once closes it; reusing it throws `IllegalStateException`.
- **Why `parallelStream()` Introduces Concurrency Concerns:**
  1. Mutating shared non-thread-safe lists/counters inside `forEach` causes race conditions and lost updates.
  2. For small elevator request queues (e.g., 5–20 requests), `ForkJoinPool` splitting overhead is *slower* than sequential streams.
  3. Parallel execution can reorder floor notifications unless ordering is explicitly preserved (`forEachOrdered`), breaking deterministic elevator dispatch.

**Verified Run Output:**
```text
[PASS] M4 Case Study 4: State Machine, EventBus, Chain/Functional Pipeline, and Stream checks passed!
```

---

## Case Study 5: Hospital Infrastructure Management – Anti-patterns, Refactoring and Design Validation

**Source Code:** [`M4_CaseStudy5_HospitalInfrastructure/`](./M4_CaseStudy5_HospitalInfrastructure/src/m4hospital/)

### Q1. Design Autopsy: God Class, Anaemic Domain Model, and Pattern-itis

1. **God Class (`HospitalManagement`):** Centralizes facility beds, biomedical calibration, maintenance tickets, diagnostics, and emergency alerts → every change risks breaking unrelated hospital workflows.
2. **Anaemic Domain Model:** `WardRoom` and `Equipment` are reduced to getter/setter bags while all invariant checks (`beds > 0`, `operationalBeds`, calibration readiness) live in giant procedural managers, duplicating rules across callers.
3. **Pattern-itis:** Wrapping trivial one-line calls in unnecessary Factories, Builders, and Visitors increases class count and indirection without solving an actual axis of change.

---

### Q2. Five-Commit Incremental Refactoring Strategy & Characterization Tests

1. **Commit 1 — Characterization Tests:** Write end-to-end characterization tests pinning the exact observable outputs of `HospitalManagement` before changing any production code.
2. **Commit 2 — Enrich Anaemic Models:** Move bed-capacity and readiness invariants into [`FacilityHierarchy`](./M4_CaseStudy5_HospitalInfrastructure/src/m4hospital/domain/FacilityHierarchy.java) (`WardRoom`, `DepartmentWing`). Re-run characterization tests.
3. **Commit 3 — Extract Domain Ports & Services:** Extract [`EquipmentGatewayPort`](./M4_CaseStudy5_HospitalInfrastructure/src/m4hospital/domain/EquipmentGatewayPort.java) and [`FacilityMaintenanceService`](./M4_CaseStudy5_HospitalInfrastructure/src/m4hospital/domain/FacilityMaintenanceService.java). Re-run characterization tests.
4. **Commit 4 — Isolate Infrastructure Stack:** Move vendor SDK adapters, caching proxy, and audit decorator into [`EquipmentGatewayStack`](./M4_CaseStudy5_HospitalInfrastructure/src/m4hospital/infrastructure/EquipmentGatewayStack.java). Re-run characterization tests.
5. **Commit 5 — Prune Pattern-itis & Enforce Architecture Tests:** Delete unused abstractions and add [`ArchitectureDesignValidator`](./M4_CaseStudy5_HospitalInfrastructure/src/m4hospital/validation/ArchitectureDesignValidator.java) to lock in clean dependency boundaries.

**Role of Characterization Tests:** They act as a behavioral safety net after every small commit, ensuring structural refactoring never alters existing hospital behavior silently.

---

### Q3. Facility Composite & Gateway Integration Stack

- **Composite ([`FacilityHierarchy`](./M4_CaseStudy5_HospitalInfrastructure/src/m4hospital/domain/FacilityHierarchy.java)):** `FacilityComponent` unifies `WardRoom` (leaf) and `DepartmentWing` (composite) for `totalBeds()` and `operationalBeds()`.
- **Gateway Stack ([`EquipmentGatewayStack`](./M4_CaseStudy5_HospitalInfrastructure/src/m4hospital/infrastructure/EquipmentGatewayStack.java)):**
  - *Stage 1 (Outer):* `AuditEquipmentDecorator` (records every check)
  - *Stage 2 (Middle):* `CachingEquipmentProxy` (caches repeated equipment queries, lifetime = application/TTL scope)
  - *Stage 3 (Inner):* `VendorEquipmentAdapter` → `VendorBiomedSdk` (translates vendor codes `200`/`503` into domain statuses; constructed in Composition Root).

---

### Q4. Custom Annotations & Reflection-Based Build Validation

Defined [`@DomainService`](./M4_CaseStudy5_HospitalInfrastructure/src/m4hospital/validation/DomainService.java) and [`@SingleResponsibility`](./M4_CaseStudy5_HospitalInfrastructure/src/m4hospital/validation/SingleResponsibility.java) with `@Retention(RetentionPolicy.RUNTIME)`.
[`ArchitectureDesignValidator`](./M4_CaseStudy5_HospitalInfrastructure/src/m4hospital/validation/ArchitectureDesignValidator.java) uses Java Reflection (`getAnnotation`, `getDeclaredFields`) in automated tests to fail the build whenever a `@DomainService`:
- Lacks a non-blank `@SingleResponsibility(concern=...)`,
- Exceeds `maxDependencies`, or
- Holds a field referencing `.infrastructure.` or `java.sql.*`.

**Why Design Validation Over Runtime Magic:** Using annotations for automated architectural fitness tests keeps business code pure, transparent, and free of reflection-driven hidden control flow in production.

**Verified Run Output:**
```text
[PASS] Reflection validator approved FacilityMaintenanceService.
[PASS] Reflection validator caught 3 design violations on ViolatingGodService:
  - ViolatingGodService: missing non-blank @SingleResponsibility annotation.
  - ViolatingGodService: has 3 fields/dependencies, exceeding maxDependencies=2
  - ViolatingGodService: depends directly on infrastructure type m4hospital.infrastructure.EquipmentGatewayStack$VendorBiomedSdk
[PASS] M4 Case Study 5: Composite, Gateway Stack, and Reflection Validation passed!
```

---

### Q5. Evaluation & When No Pattern Is Preferable (YAGNI)

| Metric | Before (God + Anaemic + Pattern-itis) | After (Clean Modular Design) |
| :--- | :--- | :--- |
| **Coupling** | High external + content coupling | Low; inward DIP to ports only |
| **Cohesion** | Low (mixed UI/DB/hardware/domain logic) | High (`FacilityMaintenanceService`, `WardRoom`) |
| **Dependency Direction** | Domain depends on Vendor SDK & SQL | Infrastructure adapts inward to Domain |
| **Testability** | Slow; requires real SDK/DB | Fast; isolated unit + reflection architecture tests |
| **Blast Radius** | Cross-module edits for any change | Localized to 1 adapter or 1 domain class |

**When Applying No Pattern Is Preferable (YAGNI):**
- When there is only **one** implementation and no evidence in requirements or commit history of a second variant (avoid preemptive interfaces/Abstract Factories).
- For simple data-transfer records or straightforward 3-line conditionals that are clearer as plain Java methods than a Strategy + Factory hierarchy.
- **YAGNI Principle:** Every unused abstraction carries a permanent readability and maintenance cost; add patterns when a real second axis of change arrives, not for hypothetical future scenarios.

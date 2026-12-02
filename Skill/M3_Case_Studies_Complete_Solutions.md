# Case Studies – M3: Design by Contract, Liskov Substitution Principle, and Cost of Change

**Course:** Advanced Object-Oriented Programming with Java (`25CS2205E`)  
**Module:** M3 – The Cost of Change  
**Student:** M. Pramod (`2520030111`, SEC-4)  
**Topics:** Design by Contract (DbC), SOLID Principles, Liskov Substitution Principle (LSP), Interfaces, Abstract Classes, Sealed Classes, Contract Testing, and Design Patterns.

---

## Table of Contents
1. [Case Study 1: Smart Parking Management System – Design by Contract](#case-study-1-smart-parking-management-system--design-by-contract)
2. [Case Study 2: Online Banking System – Liskov Substitution Principle](#case-study-2-online-banking-system--liskov-substitution-principle)
3. [Case Study 3: University Course Registration System – Interfaces, Abstract Classes, and Sealed Classes](#case-study-3-university-course-registration-system--interfaces-abstract-classes-and-sealed-classes)
4. [Case Study 4: E-Commerce Order Processing System – Contract Testing and Debugging](#case-study-4-e-commerce-order-processing-system--contract-testing-and-debugging)
5. [Case Study 5: Hospital Management System – The Cost of Change and SOLID Principles](#case-study-5-hospital-management-system--the-cost-of-change-and-solid-principles)

---

## Case Study 1: Smart Parking Management System – Design by Contract

**Source Code:** [`CaseStudy1_SmartParking/`](./CaseStudy1_SmartParking/src/smartparking/)

### Q1. Preconditions, Postconditions, Class Invariants, and Six Additional Contract Clauses

#### Preconditions
- **`allocateSpot(Vehicle vehicle)`**:
  - `vehicle != null`
  - `vehicle.getLicensePlate()` is non-null, non-blank, and does not already hold an active `ParkingTicket` in this allocator.
- **`releaseSpot(ParkingTicket ticket)`**:
  - `ticket != null`
  - `isTicketActive(ticket.getTicketId()) == true` (ticket belongs to this allocator and has not already been released).
- **`inspectSpot(String spotId)` / `isTicketActive(String ticketId)`**:
  - Identifier argument is non-null (and `spotId` is non-blank).

#### Postconditions
- **`allocateSpot(Vehicle vehicle)`**:
  - If an eligible spot exists, returns `Optional.of(ticket)` where `ticket != null`, `ticket.getLicensePlate().equals(vehicle.getLicensePlate())`, the assigned `ParkingSpot` satisfies `spot.isEligibleFor(vehicle)` prior to occupation and transitions to `occupied == true`, `isTicketActive(ticket.getTicketId()) == true`, and `getAvailableSpotCount() == old(getAvailableSpotCount()) - 1`.
  - If no eligible spot exists, returns `Optional.empty()` and leaves all counts, spots, and active tickets unchanged.
- **`releaseSpot(ParkingTicket ticket)`**:
  - `isTicketActive(ticket.getTicketId()) == false`, the associated spot transitions to `occupied == false`, and `getAvailableSpotCount() == old(getAvailableSpotCount()) + 1`.

#### Class Invariants
- **INV-1 (Conservation of Spots):** `getAvailableSpotCount() + getOccupiedSpotCount() == getTotalSpotCount()`, and `0 <= getAvailableSpotCount() <= getTotalSpotCount()`.
- **INV-2 (Bijective Occupancy):** Every active `ParkingTicket` maps to a unique occupied `ParkingSpot`, and every occupied spot corresponds to exactly one active ticket for its recorded license plate.
- **INV-3 (Restriction Consistency):** No occupied spot violates `allowedType` or `permitRequired` eligibility rules.
- **INV-4 (Non-Negative Positive Capacity):** `getTotalSpotCount() > 0` and all `spotId` values are unique and non-blank.

#### Six Additional Contract Clauses (Not Part of Method Signatures)
1. **Clause 1 — No Double-Allocation (Mutual Exclusion):** An occupied spot must never be assigned to a second vehicle until `releaseSpot` completes.
2. **Clause 2 — No Duplicate Active Vehicle Entry:** One license plate cannot simultaneously hold two active parking tickets in the same allocator.
3. **Clause 3 — Failure Atomicity (Strong Exception Safety):** When `allocateSpot` or `releaseSpot` throws an exception or returns `Optional.empty()`, all occupancies, active tickets, and spot counts remain in their exact pre-call state.
4. **Clause 4 — Defensive Copying / Snapshot Isolation:** `inspectSpot(String)` returns an isolated snapshot (`ParkingSpot.snapshot()`), so mutating the returned object never mutates internal allocator state.
5. **Clause 5 — Non-Idempotent Strict Release:** Releasing the same `ParkingTicket` twice must fail with `IllegalStateException` rather than silently succeeding or incrementing `availableCount`.
6. **Clause 6 — Thread-Safe Serialization:** Concurrent allocation/release requests must serialize cleanly (`synchronized`) without race conditions or invariant drift.

---

### Q2. `SpotAllocator` Interface Contract Using Javadoc

The complete contract-first Javadoc specification is defined in [`SpotAllocator.java`](./CaseStudy1_SmartParking/src/smartparking/SpotAllocator.java), documenting class invariants (`INV-1`–`INV-4`), the six non-signature clauses, and method-level preconditions, postconditions, and `@throws` semantics before any concrete strategy is implemented.

---

### Q3. Three Implementations of `SpotAllocator` and Contract Satisfaction

All three extend [`AbstractSpotAllocator`](./CaseStudy1_SmartParking/src/smartparking/AbstractSpotAllocator.java), which enforces preconditions, invariants, failure atomicity, snapshot isolation, and synchronized state transitions while delegating spot selection (`selectSpot`) to each concrete strategy:

1. **[`NearestFirstSpotAllocator`](./CaseStudy1_SmartParking/src/smartparking/NearestFirstSpotAllocator.java):** Picks the eligible spot with the lowest floor and lexicographically smallest `spotId`. Satisfies the contract because `AbstractSpotAllocator` pre-filters `spotsById` using `spot.isEligibleFor(vehicle)` and verifies postconditions atomically.
2. **[`ZonePrioritySpotAllocator`](./CaseStudy1_SmartParking/src/smartparking/ZonePrioritySpotAllocator.java):** Ranks exact vehicle-type zone matches (`spot.getAllowedType() == vehicle.getType()`) ahead of permitted fallback spots (such as an `EV` using a `GENERAL_ZONE` `CAR` spot when `EV_CHARGING_ZONE` is full), then breaks ties by floor and `spotId`.
3. **[`LoadBalancedFloorAllocator`](./CaseStudy1_SmartParking/src/smartparking/LoadBalancedFloorAllocator.java):** Counts current occupancies per floor and picks an eligible spot on the least-occupied floor to reduce congestion while preserving all restriction and conservation invariants.

---

### Q4. Common Contract-Testing Suite & Saboteur Detection

[`SpotAllocatorContractTest`](./CaseStudy1_SmartParking/src/smartparking/SpotAllocatorContractTest.java) runs 6 interface-level contract tests identically across all implementations, plus [`SaboteurSpotAllocator`](./CaseStudy1_SmartParking/src/smartparking/SaboteurSpotAllocator.java):

- **Saboteur Defects & Detection:**
  1. Allocates `spots.get(0)` regardless of restrictions/occupancy → caught by `testRestrictionAndPermitEnforcement` and `testNoDoubleAllocationAndConservationInvariant`.
  2. Fails to reject duplicate active license plates → caught by `testDuplicateActivePlateRejectedWithFailureAtomicity`.
  3. Allows double-release and corrupts `availableCount` → caught by `testReleaseAndDoubleReleaseRejected`.
  4. Returns internal `ParkingSpot` reference instead of snapshot → caught by `testDefensiveSnapshotIsolation`.

**Verified Run Output:**
```text
[NearestFirstSpotAllocator] Passed: 6/6, Failed: 0
[ZonePrioritySpotAllocator] Passed: 6/6, Failed: 0
[LoadBalancedFloorAllocator] Passed: 6/6, Failed: 0

--- Running SaboteurSpotAllocator against Contract Suite ---
[SaboteurSpotAllocator] Passed: 1/6, Failed: 5
  [CAUGHT] Postcondition/INV-3: vehicle & permit restrictions enforced -> VIP without permit must not be allocated a VIP permit-required spot.
  [CAUGHT] Clause 1 & INV-1: no double-allocation & spot conservation -> Double-allocated same spot F0-TW-1 to two cars!
  [CAUGHT] Clause 2 & Clause 3: duplicate plate rejected with failure atomicity -> Duplicate active license plate was not rejected.
  [CAUGHT] Clause 5 & Postcondition: release works once, double-release throws -> Double-release did not throw IllegalStateException.
  [CAUGHT] Clause 4: inspectSpot returns isolated defensive snapshot -> External mutation of inspected ParkingSpot leaked into internal state.
```

---

### Q5. Caller vs. Implementer Contract Violation Analysis

| Violation Scenario | Violated Clause | Responsible Party | Reason |
| :--- | :--- | :--- | :--- |
| Passing `null` to `allocateSpot(null)` or `releaseSpot(null)` | Precondition (`vehicle != null`, `ticket != null`) | **Caller** | Client failed to satisfy input precondition. |
| Calling `allocateSpot` for a plate already parked inside the lot | Clause 2 / Precondition | **Caller** | Client requested duplicate active entry. |
| Calling `releaseSpot(ticket)` twice with the same ticket | Clause 5 / Precondition | **Caller** | Client attempted release on an already-released ticket. |
| Assigning a non-permit VIP vehicle to a permit-required VIP spot | Postcondition / INV-3 | **Implementer** | Allocator violated eligibility & zone restriction rules. |
| Assigning the same spot to two concurrent vehicles | Clause 1 / INV-2 | **Implementer** | Allocator broke mutual exclusion / bijective occupancy. |
| Decrementing `availableCount` before throwing an exception | Clause 3 / INV-1 | **Implementer** | Implementer failed strong exception safety (failure atomicity). |
| Returning mutable internal `ParkingSpot` from `inspectSpot` | Clause 4 | **Implementer** | Implementer leaked internal representation. |

---

## Case Study 2: Online Banking System – Liskov Substitution Principle

**Source Code:** [`CaseStudy2_OnlineBanking/`](./CaseStudy2_OnlineBanking/src/banking/)

### Q1. Applying LSP to `BankAccount` and Its Subclasses

The **Liskov Substitution Principle (LSP)** states that if `S` is a subtype of `T`, objects of type `T` in a program may be replaced with objects of type `S` without altering any desirable behavioral properties (correctness, invariants, exception expectations) of the program.

In the banking system, a naive `BankAccount` class that forces `withdraw(double)`, `deposit(double)`, and `applyMonthlyInterest()` onto `SavingsAccount`, `CurrentAccount`, and `FixedDepositAccount` violates LSP because a `FixedDepositAccount` is term-locked (cannot fulfill `withdraw()`), and a `CurrentAccount` typically does not earn interest. Applying LSP means placing **only universally valid behavior** in `BankAccount` and separating optional capabilities into behavioral abstractions (`DepositableAccount`, `WithdrawableAccount`, `InterestBearingAccount`, `MaturityBoundAccount`).

---

### Q2. Direction of Preconditions and Postconditions When Overriding

Under behavioral subtyping (Liskov & Wing):
- **Preconditions must be the same or WEAKENED (contravariant):** A subtype may accept *more* inputs than its supertype, never fewer.
  - *Banking Example:* If `WithdrawableAccount.withdraw(amount)` specifies precondition `0 < amount <= getAvailableFunds()`, a `CurrentAccount` with overdraft weakens the effective balance constraint by including `overdraftLimit` in `getAvailableFunds()`. Conversely, if a subclass adds `amount >= 500`, it **strengthens** the precondition and breaks callers passing `100`.
- **Postconditions must be the same or STRENGTHENED (covariant):** A subtype must guarantee *at least* everything the supertype promises, and may guarantee more.
  - *Banking Example:* If `InterestBearingAccount.creditMonthlyInterest()` promises `credited >= 0` and `balance == old(balance) + credited`, a `FixedDepositAccount` returning `> 0` on active deposits satisfies and strengthens this postcondition. Returning `0` silently via an empty `applyMonthlyInterest()` when the base contract promises positive interest on active balances **weakens** the postcondition.

---

### Q3. Analysis of the Four LSP Violation Signals

Demonstrated in [`LspViolationDemo.java`](./CaseStudy2_OnlineBanking/src/banking/LspViolationDemo.java):

1. **Throwing an unexpected exception in an overridden method:** `FlawedFixedDepositAccount.withdraw()` throws `UnsupportedOperationException`. Any polymorphic caller (`chargeFee(FlawedBankAccount)`) that checked `amount <= account.getBalance()` crashes unexpectedly at runtime.
2. **Providing an empty overridden method:** `FlawedCurrentAccount.applyMonthlyInterest()` is a silent no-op. Batch interest jobs assume interest was credited and audit reports silently lose consistency.
3. **Introducing additional preconditions:** `FlawedSavingsAccount.withdraw()` enforces `amount >= 500` and `balance - amount >= 1000` even though `FlawedBankAccount`'s contract promises any `amount <= balance` succeeds.
4. **Using `instanceof` checks to distinguish subclasses:** `if (account instanceof FlawedFixedDepositAccount)` in `processAutomatedFee` leaks subtype awareness into client code, violates OCP, and proves the parent contract is untrustworthy.

---

### Q4. Redesigned LSP-Compliant Hierarchy

- [`BankAccount`](./CaseStudy2_OnlineBanking/src/banking/BankAccount.java): Common root (`getAccountNumber()`, `getHolderName()`, `getBalance()`, `getLedger()`). Implemented via [`AbstractBankAccount`](./CaseStudy2_OnlineBanking/src/banking/AbstractBankAccount.java) by all three accounts.
- [`DepositableAccount`](./CaseStudy2_OnlineBanking/src/banking/DepositableAccount.java): Implemented by [`SavingsAccount`](./CaseStudy2_OnlineBanking/src/banking/SavingsAccount.java) and [`CurrentAccount`](./CaseStudy2_OnlineBanking/src/banking/CurrentAccount.java).
- [`WithdrawableAccount`](./CaseStudy2_OnlineBanking/src/banking/WithdrawableAccount.java): Exposes `getAvailableFunds()` explicitly so the precondition `0 < amount <= getAvailableFunds()` is uniform across `SavingsAccount` (`balance - minimumBalance`) and `CurrentAccount` (`balance + overdraftLimit`).
- [`InterestBearingAccount`](./CaseStudy2_OnlineBanking/src/banking/InterestBearingAccount.java): Implemented by `SavingsAccount` and [`FixedDepositAccount`](./CaseStudy2_OnlineBanking/src/banking/FixedDepositAccount.java).
- [`MaturityBoundAccount`](./CaseStudy2_OnlineBanking/src/banking/MaturityBoundAccount.java): Implemented by `FixedDepositAccount` (`isMatured()`, `markMatured()`, `redeemAtMaturity()`).

---

### Q5. Substitutability Tests & LSP Breakage Demonstration

[`LspVerificationTest.java`](./CaseStudy2_OnlineBanking/src/banking/LspVerificationTest.java) verifies all four redesigned abstractions polymorphically and reproduces the runtime crashes in `LspViolationDemo`.

**Verified Run Output:**
```text
[PASS] BankAccount substitutability verified for Savings, Current, FixedDeposit.
[PASS] DepositableAccount substitutability verified.
[PASS] WithdrawableAccount substitutability verified (no hidden preconditions).
[PASS] InterestBearingAccount substitutability verified.
[PASS] Demonstrated LSP breakage in flawed hierarchy (exceptions + strengthened pre + instanceof).
All Case Study 2 LSP verification tests passed!
```

---

## Case Study 3: University Course Registration System – Interfaces, Abstract Classes, and Sealed Classes

**Source Code:** [`CaseStudy3_CourseRegistration/`](./CaseStudy3_CourseRegistration/src/registration/)

### Q1. Differentiating Interfaces, Abstract Classes, and Sealed Classes

| Aspect | Interface | Abstract Class | Sealed Class (`sealed`) |
| :--- | :--- | :--- | :--- |
| **Primary Purpose** | Defines a capability/role contract (`Registerable`, `Assessable`). | Shares common state, constructor invariants, and partial behavior (`Course`). | Establishes a **closed, finite** type hierarchy (`permits RegularCourse, LabCourse, ElectiveCourse, ResearchCourse`). |
| **Fields & Constructors** | No mutable instance fields; no constructors. | Can hold mutable state (`enrolledStudents`) and protected constructors. | Same as class/abstract class, plus explicit `permits` list. |
| **Multiple Inheritance** | A class can implement multiple interfaces (`LabCourse implements Assessable, LabResourceAllocatable`). | Single inheritance only (`extends Course`). | Single inheritance, plus each permitted subclass must declare `final`, `sealed`, or `non-sealed`. |
| **Course System Example** | `PrerequisiteCheckable` lets any enrollable offering declare prerequisite logic. | `Course` stores `courseCode`, `title`, `credits`, `maxSeats`, and shared seat-tracking logic. | `sealed abstract class Course` guarantees exhaustive `switch` policy handling without unknown subtypes. |

---

### Q2. Role-Based Interfaces (`Registerable`, `Assessable`, `PrerequisiteCheckable`)

- [`Registerable`](./CaseStudy3_CourseRegistration/src/registration/Registerable.java): Seat capacity, enrollment count, `hasAvailableSeat()`, `enrollStudent()`, `dropStudent()`.
- [`Assessable`](./CaseStudy3_CourseRegistration/src/registration/Assessable.java): `getAssessmentBreakdown()` and `computeWeightedScore(internalScore, examScore)` — implemented by [`RegularCourse`](./CaseStudy3_CourseRegistration/src/registration/RegularCourse.java), [`LabCourse`](./CaseStudy3_CourseRegistration/src/registration/LabCourse.java), and [`ElectiveCourse`](./CaseStudy3_CourseRegistration/src/registration/ElectiveCourse.java), while [`ResearchCourse`](./CaseStudy3_CourseRegistration/src/registration/ResearchCourse.java) avoids fake numeric exam formulas.
- [`PrerequisiteCheckable`](./CaseStudy3_CourseRegistration/src/registration/PrerequisiteCheckable.java): `getRequiredPrerequisites()` and `satisfiesPrerequisites(Set<String>)`.
- Role-specific additions: [`LabResourceAllocatable`](./CaseStudy3_CourseRegistration/src/registration/LabResourceAllocatable.java) and [`ResearchSupervisable`](./CaseStudy3_CourseRegistration/src/registration/ResearchSupervisable.java).

**How Role Interfaces Improve Flexibility:** Services depend only on the roles they actually use (e.g., `CourseRegistrationService.registerStudent` accepts `<T extends Registerable & PrerequisiteCheckable>`), allowing grading, lab safety scheduling, and thesis advising to evolve independently.

---

### Q3. Applying Interface Segregation Principle (ISP) & Improving Unit Testing

Before ISP, a bloated `CourseOperations` interface forces `ResearchCourse` to implement `getLabRoom()` and `computeExamScore()`, coupling every test fixture to irrelevant methods. After ISP, [`CourseRegistrationTest.StubCourse`](./CaseStudy3_CourseRegistration/src/registration/CourseRegistrationTest.java) implements **only** `Registerable` and `PrerequisiteCheckable` to unit-test `CourseRegistrationService.registerStudent`, requiring zero lab or grading stubs.

---

### Q4. Sealed Class Hierarchy & Closed Contracts

[`Course.java`](./CaseStudy3_CourseRegistration/src/registration/Course.java) is declared as:
```java
public sealed abstract class Course implements Registerable, PrerequisiteCheckable
        permits RegularCourse, LabCourse, ElectiveCourse, ResearchCourse
```
- `RegularCourse`, `LabCourse`, and `ResearchCourse` are `final` (fully closed leaves).
- `ElectiveCourse` is `non-sealed`, demonstrating controlled extension for future specialized elective tracks while keeping the top-level categories closed.
- In [`CourseRegistrationService.describeRegistrationPolicy(Course)`](./CaseStudy3_CourseRegistration/src/registration/CourseRegistrationService.java), Java's compiler proves the `switch (course)` pattern-matching block covers all four permitted subtypes without a fragile `default` branch. If a new permitted course subtype is ever added to `Course`, the compiler immediately flags every policy `switch` that must be updated.

---

### Q5. Design Evaluation

| Criterion | Single Abstract Class | Role-Based ISP Interfaces | Hybrid (Sealed `Course` + ISP Role Interfaces) |
| :--- | :--- | :--- | :--- |
| **Extensibility** | Low; grows bloated with empty/throwing overrides. | High; any class can adopt any role. | Balanced; open for behaviors via roles, explicitly controlled for core course kinds (`non-sealed` where desired). |
| **Coupling** | High; all clients depend on the fat base class. | Very low; clients depend on minimal roles. | Low for services using role interfaces; compiler-checked for policy switches. |
| **Maintainability** | Poor; conditionals proliferate. | Good, though scattered implementations need care. | High; shared state in `Course`, clean roles, exhaustive pattern matching. |
| **Cost of New Course Type** | High (must override irrelevant methods). | Low (implement needed roles). | Low–Moderate (add to `permits` + compiler guides every `switch` site safely, or extend `non-sealed ElectiveCourse`). |

**Verified Run Output:**
```text
[PASS] ISP lightweight unit test passed with minimal StubCourse.
  Policy -> 25CS2205E [Regular, core=true, grading=40% Internal + 60% End-Semester Exam]
    Weighted score (85, 90) = 88.0
  Policy -> 25CS2205L [Lab in LAB-302, safetyRequired=true]
    Weighted score (85, 90) = 87.0
  Policy -> 25CS3101 [Elective Track=Systems]
    Weighted score (85, 90) = 87.5
  Policy -> 25CS4999 [Research Advisor=Dr. Rao, domain=Software Architecture]
[PASS] Sealed hierarchy, role interfaces, and prerequisite enforcement passed!
```

---

## Case Study 4: E-Commerce Order Processing System – Contract Testing and Debugging

**Source Code:** [`CaseStudy4_EcommercePayment/`](./CaseStudy4_EcommercePayment/src/payment/)

### Q1. Preconditions, Postconditions, and Invariants for `PaymentProcessor`

Defined in [`PaymentProcessor.java`](./CaseStudy4_EcommercePayment/src/payment/PaymentProcessor.java) using `BigDecimal` for exact monetary precision:
- **Invariants:**
  - `INV-1`: For every stored transaction, `0 <= refundedAmount <= capturedAmount`.
  - `INV-2`: Only `SUCCESS` transactions may transition to `REFUNDED`; `FAILED` transactions capture `BigDecimal.ZERO`.
  - `INV-3`: Every `processPayment` call produces a unique non-blank `transactionId` consistently tracked by `getStatus(String)`.
- **`processPayment(PaymentRequest)`**:
  - *Preconditions:* `request != null` and `request.getAmount().compareTo(BigDecimal.ZERO) > 0`.
  - *Postconditions:* Non-null `PaymentResult`; status is `SUCCESS` (capturing exact `request.getAmount()`) or `FAILED` (capturing `0`); `getStatus(result.getTransactionId())` matches.
- **`refund(String transactionId, BigDecimal amount)`**:
  - *Preconditions:* Non-blank existing `transactionId` in `SUCCESS` state, `amount > 0`, and `amount <= remainingRefundableAmount`.
  - *Postconditions:* Updates cumulative refunded amount; transitions status to `REFUNDED` once fully refunded; never exceeds captured amount.

---

### Q2. Credit Card, UPI, and Net Banking Implementations

[`AbstractPaymentProcessor`](./CaseStudy4_EcommercePayment/src/payment/AbstractPaymentProcessor.java) enforces validation, `BigDecimal` refund accounting, status transitions, and synchronization uniformly across all channels:
- [`CreditCardProcessor`](./CaseStudy4_EcommercePayment/src/payment/CreditCardProcessor.java): Validates numeric card credential length, rejects issuer-declined suffix (`0000`), and enforces card single-transaction cap (`200000.00`).
- [`UpiProcessor`](./CaseStudy4_EcommercePayment/src/payment/UpiProcessor.java): Validates `user@bank` VPA syntax, rejects `blocked@` handles, and enforces UPI transaction cap (`100000.00`).
- [`NetBankingProcessor`](./CaseStudy4_EcommercePayment/src/payment/NetBankingProcessor.java): Validates bank code and rejects unavailable gateway (`BANK-DOWN`).

---

### Q3. Reusable Contract-Testing Suite

[`PaymentProcessorContractTest`](./CaseStudy4_EcommercePayment/src/payment/PaymentProcessorContractTest.java) runs the exact same 5 contract checks against any `Supplier<PaymentProcessor>` without changing a single assertion for Credit Card, UPI, Net Banking, or the redesigned processor.

**Verified Run Output:**
```text
[CreditCardProcessor] Passed: 5/5, Failed: 0
[UpiProcessor] Passed: 5/5, Failed: 0
[NetBankingProcessor] Passed: 5/5, Failed: 0
[RedesignedPaymentProcessor] Passed: 5/5, Failed: 0
[DefectivePaymentProcessor (Autopsy)] Passed: 1/5, Failed: 4
  [VIOLATION] Precondition: rejects null request and amount <= 0 -> AssertionError: Accepted non-positive amount: 0.00
  [VIOLATION] INV-2: declined credential returns FAILED with 0 captured and blocks refund -> AssertionError: Declined credential returned SUCCESS
  [VIOLATION] INV-1: partial + full refund within bounds; over-refund & double-refund rejected -> AssertionError: Partial refund should leave status SUCCESS.
  [VIOLATION] Status/Refund safety: unknown ID returns empty Optional and refund throws -> NullPointerException: Cannot invoke "payment.PaymentStatus.toString()" because "<local2>" is null
```

---

### Q4. Analysis of Sample Java Runtime Errors & Exceptions

| Runtime Error / Exception | Triggering Code Pattern | Violated Contract Clause | Responsible Party |
| :--- | :--- | :--- | :--- |
| `NullPointerException` in `getStatus("UNKNOWN")` | Calling `statuses.get(id).toString()` when map returns `null` | Postcondition of `getStatus`: must return `Optional.empty()` on unknown ID | **Implementer** |
| `NullPointerException` when caller passes `processPayment(null)` | Client omits `PaymentRequest` instance | Precondition `request != null` | **Caller** |
| `IllegalArgumentException` on `processPayment` with `-50.00` | Client submits negative order total | Precondition `amount > 0` | **Caller** |
| `IllegalStateException` on `refund` of `FAILED` or `REFUNDED` txn | Client attempts duplicate or invalid-state refund | Precondition (`status == SUCCESS` & within remaining balance) | **Caller** (if invoked wrongly) / **Implementer** (if implementer failed to reject it!) |
| Floating-point rounding drift (`0.1 + 0.2 != 0.3`) with `double` | Partial refunds fail equality check `refunded == captured` | `INV-1` exact monetary ledger accounting | **Implementer** (using `double` instead of `BigDecimal` / integer paise) |

---

### Q5. Design Autopsy of `DefectivePaymentProcessor` & Redesign

- **Autopsy of [`DefectivePaymentProcessor`](./CaseStudy4_EcommercePayment/src/payment/DefectivePaymentProcessor.java):**
  1. Accepted `amount <= 0` (no precondition guard).
  2. Marked every request `SUCCESS` regardless of declined/empty credential (`INV-2` violation).
  3. Returned `null` from `refund()` on unknown IDs instead of throwing `IllegalArgumentException`.
  4. Allowed over-refunds and duplicate refunds without tracking `capturedAmount` vs `refundedAmount` (`INV-1` violation).
  5. Dereferenced `null` in `getStatus()` on unknown IDs, crashing with `NullPointerException`.
- **Redesign ([`RedesignedPaymentProcessor`](./CaseStudy4_EcommercePayment/src/payment/RedesignedPaymentProcessor.java)):** Extends `AbstractPaymentProcessor`, delegates strict credential checks to `authorizeChannel`, inherits `BigDecimal` ledger tracking and defensive precondition/invariant checks, and passes **5/5** contract tests.

---

## Case Study 5: Hospital Management System – The Cost of Change and SOLID Principles

**Source Code:** [`CaseStudy5_HospitalManagement/`](./CaseStudy5_HospitalManagement/src/hospital/)

### Q1. Major Sources of Coupling and Cost of Change

1. **God Class (`HospitalManager`):** Combines patient validation, SQL persistence, billing calculations, lab routing, and SMS notifications → every change risks breaking unrelated workflows (*Divergent Change*).
2. **Concrete Instantiation (`new` everywhere):** Services directly instantiate `MySqlPatientDao` or `EmailSender`, making isolated unit testing impossible without live databases/APIs.
3. **Fat `HospitalService` Interface:** Forces non-lab services to implement specimen methods and radiology methods.
4. **Conditional Branching (`if-else` / `switch` chains):** Adding a new billing plan or diagnostic test forces edits across billing, reporting, and factory code (*Shotgun Surgery* and regression defects).

---

### Q2. Applying SRP and OCP to Patient Registration and Billing

- **SRP in Patient Registration:**
  - [`Patient`](./CaseStudy5_HospitalManagement/src/hospital/Patient.java): Domain entity only.
  - [`PatientValidator`](./CaseStudy5_HospitalManagement/src/hospital/PatientValidator.java): Validation rules only.
  - [`PatientRepository`](./CaseStudy5_HospitalManagement/src/hospital/PatientRepository.java) / [`InMemoryPatientRepository`](./CaseStudy5_HospitalManagement/src/hospital/InMemoryPatientRepository.java): Persistence only.
  - [`PatientRegistrationService`](./CaseStudy5_HospitalManagement/src/hospital/PatientRegistrationService.java): Coordinates registration and emits domain events.
- **OCP in Billing:**
  - [`BillingStrategy`](./CaseStudy5_HospitalManagement/src/hospital/BillingStrategy.java) (`SelfPayBillingStrategy`, `InsuranceBillingStrategy`, plus any future discount/corporate plan) plugs into [`BillingService`](./CaseStudy5_HospitalManagement/src/hospital/BillingService.java) without modifying `BillingService`.

---

### Q3. Applying LSP and ISP to Diagnostic & Medical Services

- **ISP:** Instead of one fat service interface, [`DiagnosticService`](./CaseStudy5_HospitalManagement/src/hospital/DiagnosticService.java) defines only `getServiceCode()`, `getFee()`, and `perform(Patient)`. Specialized capabilities live in [`SampleCollectable`](./CaseStudy5_HospitalManagement/src/hospital/SampleCollectable.java) (`BloodPanelService`) and [`ImagingCapable`](./CaseStudy5_HospitalManagement/src/hospital/ImagingCapable.java) (`MriScanService`).
- **LSP:** Every `DiagnosticService` implementation (including a newly added `TelemedicineConsultService` in [`HospitalSystemTest`](./CaseStudy5_HospitalManagement/src/hospital/HospitalSystemTest.java)) fulfills the exact same postcondition: returning a non-null [`DiagnosticReport`](./CaseStudy5_HospitalManagement/src/hospital/DiagnosticReport.java) with valid findings and fee, with zero `UnsupportedOperationException` overrides.

---

### Q4. Applying DIP and Design Patterns (Strategy, Factory, Observer)

- **Dependency Inversion Principle (DIP):** High-level services (`PatientRegistrationService`, `BillingService`) depend only on abstractions (`PatientRepository`, `BillingStrategy`, `HospitalEventListener`), never concrete implementations.
- **Strategy Pattern:** `BillingStrategy` swaps payment calculation rules dynamically (`SelfPayBillingStrategy`, `InsuranceBillingStrategy`, or runtime `SENIOR_30`).
- **Factory Pattern:** [`DiagnosticServiceFactory`](./CaseStudy5_HospitalManagement/src/hospital/DiagnosticServiceFactory.java) uses a registry (`Map<String, Supplier<DiagnosticService>>`) so new services register via `factory.register("TELE-CARDIO", TelemedicineConsultService::new)` with zero conditional edits.
- **Observer Pattern:** [`HospitalEventBus`](./CaseStudy5_HospitalManagement/src/hospital/HospitalEventBus.java) + [`HospitalEventListener`](./CaseStudy5_HospitalManagement/src/hospital/HospitalEventListener.java) broadcast `"PATIENT_REGISTERED"` and `"INVOICE_GENERATED"` to audit loggers, SMS gateways, and external FHIR integrations without coupling core hospital modules to external APIs.

---

### Q5. Original vs. Redesigned Architecture Comparison

| Dimension | Original Coupled Architecture | Redesigned SOLID + Pattern Architecture |
| :--- | :--- | :--- |
| **Maintainability** | Low; changes ripple across God classes and `if/else` chains. | High; each class has one reason to change (SRP) and isolated modules. |
| **Testability** | Difficult; requires live DB/external gateways due to hard-coded `new`. | Easy; inject `InMemoryPatientRepository`, stub listeners, and mock strategies (DIP). |
| **Extensibility** | Poor; violates OCP on every new department, test, or billing rule. | High; new services register into `DiagnosticServiceFactory`, new plans implement `BillingStrategy`, new integrations subscribe to `HospitalEventBus`. |
| **Cost of Adding a New Hospital Service** | High (edit registration, billing, factory, reporting, and retest all). | Very Low (create 1 `DiagnosticService` class + 1 `factory.register(...)` call; verified in `HospitalSystemTest` by adding `TelemedicineConsultService` with **0 edits** to existing classes). |

**Verified Run Output:**
```text
[PASS] All Case Study 5 SOLID & Design Pattern verification tests passed!
```

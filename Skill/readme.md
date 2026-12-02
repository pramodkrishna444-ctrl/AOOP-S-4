# AOOP Skill – Module M3 & M4 Case Studies

**Course:** Advanced Object-Oriented Programming with Java (`25CS2205E`)  
**Student:** M. Pramod (`2520030111`, SEC-4)

This folder contains complete Java implementations, contract/LSP/SOLID/pattern/reflection test suites, and detailed answers to all questions across **Module M3** and **Module M4**.

---

## Module M3: Design by Contract, Liskov Substitution Principle, and Cost of Change
- **Complete Solutions:** **[M3_Case_Studies_Complete_Solutions.md](./M3_Case_Studies_Complete_Solutions.md)**

| Case Study | Topic | Folder | Runner Class |
| :--- | :--- | :--- | :--- |
| **M3 – CS 1** | Smart Parking Management (`SpotAllocator` DbC + Saboteur) | [`CaseStudy1_SmartParking/`](./CaseStudy1_SmartParking/) | `smartparking.SpotAllocatorContractTest` |
| **M3 – CS 2** | Online Banking System (Liskov Substitution Principle) | [`CaseStudy2_OnlineBanking/`](./CaseStudy2_OnlineBanking/) | `banking.LspVerificationTest` |
| **M3 – CS 3** | University Course Registration (Interfaces, Abstract & Sealed Classes) | [`CaseStudy3_CourseRegistration/`](./CaseStudy3_CourseRegistration/) | `registration.CourseRegistrationTest` |
| **M3 – CS 4** | E-Commerce Order Processing (Contract Testing & Autopsy) | [`CaseStudy4_EcommercePayment/`](./CaseStudy4_EcommercePayment/) | `payment.PaymentProcessorContractTest` |
| **M3 – CS 5** | Hospital Management System (Cost of Change, SOLID & Patterns) | [`CaseStudy5_HospitalManagement/`](./CaseStudy5_HospitalManagement/) | `hospital.HospitalSystemTest` |

---

## Module M4: Failure as a First-Class Design Concern
- **Complete Solutions:** **[M4_Case_Studies_Complete_Solutions.md](./M4_Case_Studies_Complete_Solutions.md)**

| Case Study | Topic | Folder | Runner Class |
| :--- | :--- | :--- | :--- |
| **M4 – CS 1** | Smart Navigation System (Blast Radius, DIP, Ports & Adapters, LoD) | [`M4_CaseStudy1_SmartNavigation/`](./M4_CaseStudy1_SmartNavigation/) | `m4navigation.domain.DeleteInfrastructureTest` / `m4navigation.app.NavigationCompositionRoot` |
| **M4 – CS 2** | E-Commerce Platform (SOLID, Composition vs Inheritance, Creational Patterns) | [`M4_CaseStudy2_EcommercePlatform/`](./M4_CaseStudy2_EcommercePlatform/) | `m4ecommerce.EcommercePlatformTest` |
| **M4 – CS 3** | Banking Application (Adapter, Decorator, Proxy, Composite, Flyweight, Bridge, State) | [`M4_CaseStudy3_BankingPatterns/`](./M4_CaseStudy3_BankingPatterns/) | `m4banking.BankingPatternsTest` |
| **M4 – CS 4** | Smart Elevator System (State Machines, Observer, CoR, Functional & Streams) | [`M4_CaseStudy4_SmartElevator/`](./M4_CaseStudy4_SmartElevator/) | `m4elevator.ElevatorControlTest` |
| **M4 – CS 5** | Hospital Infrastructure (Anti-patterns, Refactoring, Annotations & Reflection) | [`M4_CaseStudy5_HospitalInfrastructure/`](./M4_CaseStudy5_HospitalInfrastructure/) | `m4hospital.HospitalRefactorTest` |

---

## Quick Compile & Run (Java 17+ / JDK 25)

From inside each case study directory:

```powershell
# M3 Case Studies
javac -d out src/smartparking/*.java; java -cp out smartparking.SpotAllocatorContractTest
javac -d out src/banking/*.java; java -cp out banking.LspVerificationTest
javac -d out src/registration/*.java; java -cp out registration.CourseRegistrationTest
javac -d out src/payment/*.java; java -cp out payment.PaymentProcessorContractTest
javac -d out src/hospital/*.java; java -cp out hospital.HospitalSystemTest

# M4 Case Studies
javac -d out-domain src/m4navigation/domain/*.java; java -cp out-domain m4navigation.domain.DeleteInfrastructureTest
javac -d out (Get-ChildItem -Recurse src/*.java).FullName; java -cp out m4navigation.app.NavigationCompositionRoot
javac -d out (Get-ChildItem -Recurse src/*.java).FullName; java -cp out m4ecommerce.EcommercePlatformTest
javac -d out (Get-ChildItem -Recurse src/*.java).FullName; java -cp out m4banking.BankingPatternsTest
javac -d out (Get-ChildItem -Recurse src/*.java).FullName; java -cp out m4elevator.ElevatorControlTest
javac -d out (Get-ChildItem -Recurse src/*.java).FullName; java -cp out m4hospital.HospitalRefactorTest
```

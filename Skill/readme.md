# M3 Skill – Design by Contract, Liskov Substitution Principle, and Cost of Change

**Course:** Advanced Object-Oriented Programming with Java (`25CS2205E`)  
**Student:** M. Pramod (`2520030111`, SEC-4)

This folder contains complete Java implementations, contract/LSP/SOLID test suites, and detailed answers to all 25 questions across the 5 Module M3 Case Studies.

## Complete Solutions Document
- **[M3_Case_Studies_Complete_Solutions.md](./M3_Case_Studies_Complete_Solutions.md)** — Full answers to all 5 Case Studies (Q1–Q5 each), contract tables, violation analyses, design comparisons, and verified execution outputs.

## Case Study Implementations

| Case Study | Topic | Folder & Source | Runner / Verification Class |
| :--- | :--- | :--- | :--- |
| **Case Study 1** | Smart Parking Management System (`SpotAllocator` DbC + Saboteur) | [`CaseStudy1_SmartParking/`](./CaseStudy1_SmartParking/) | `smartparking.SpotAllocatorContractTest` |
| **Case Study 2** | Online Banking System (Liskov Substitution Principle) | [`CaseStudy2_OnlineBanking/`](./CaseStudy2_OnlineBanking/) | `banking.LspVerificationTest` |
| **Case Study 3** | University Course Registration (Interfaces, Abstract & Sealed Classes) | [`CaseStudy3_CourseRegistration/`](./CaseStudy3_CourseRegistration/) | `registration.CourseRegistrationTest` |
| **Case Study 4** | E-Commerce Order Processing (Contract Testing & Autopsy) | [`CaseStudy4_EcommercePayment/`](./CaseStudy4_EcommercePayment/) | `payment.PaymentProcessorContractTest` |
| **Case Study 5** | Hospital Management System (Cost of Change, SOLID & Patterns) | [`CaseStudy5_HospitalManagement/`](./CaseStudy5_HospitalManagement/) | `hospital.HospitalSystemTest` |

## Quick Compile & Run (Java 17+ / JDK 25)

From inside each case study directory (e.g. `Skill/CaseStudy1_SmartParking`):

```powershell
# Case Study 1
mkdir out -Force; javac -d out src/smartparking/*.java; java -cp out smartparking.SpotAllocatorContractTest

# Case Study 2
mkdir out -Force; javac -d out src/banking/*.java; java -cp out banking.LspVerificationTest

# Case Study 3 (requires Java 17+ for sealed classes & pattern matching)
mkdir out -Force; javac -d out src/registration/*.java; java -cp out registration.CourseRegistrationTest

# Case Study 4
mkdir out -Force; javac -d out src/payment/*.java; java -cp out payment.PaymentProcessorContractTest

# Case Study 5
mkdir out -Force; javac -d out src/hospital/*.java; java -cp out hospital.HospitalSystemTest
```

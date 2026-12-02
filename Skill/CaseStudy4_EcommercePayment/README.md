# Case Study 4: E-Commerce Order Processing System – Contract Testing and Debugging

Full Q1–Q5 answers are in [`../M3_Case_Studies_Complete_Solutions.md`](../M3_Case_Studies_Complete_Solutions.md#case-study-4-e-commerce-order-processing-system--contract-testing-and-debugging).

## Files
- [`PaymentProcessor.java`](./src/payment/PaymentProcessor.java), [`PaymentRequest.java`](./src/payment/PaymentRequest.java), [`PaymentResult.java`](./src/payment/PaymentResult.java), [`PaymentStatus.java`](./src/payment/PaymentStatus.java) — Contract & domain types
- [`AbstractPaymentProcessor.java`](./src/payment/AbstractPaymentProcessor.java) — Shared contract & `BigDecimal` refund ledger
- [`CreditCardProcessor.java`](./src/payment/CreditCardProcessor.java), [`UpiProcessor.java`](./src/payment/UpiProcessor.java), [`NetBankingProcessor.java`](./src/payment/NetBankingProcessor.java) — Compliant payment processors
- [`DefectivePaymentProcessor.java`](./src/payment/DefectivePaymentProcessor.java) & [`RedesignedPaymentProcessor.java`](./src/payment/RedesignedPaymentProcessor.java) — Design autopsy & fixed redesign
- [`PaymentProcessorContractTest.java`](./src/payment/PaymentProcessorContractTest.java) — Reusable polymorphic contract-testing suite

## Run
```powershell
javac -d out src/payment/*.java
java -cp out payment.PaymentProcessorContractTest
```

# Case Study 2: Online Banking System – Liskov Substitution Principle

Full Q1–Q5 answers are in [`../M3_Case_Studies_Complete_Solutions.md`](../M3_Case_Studies_Complete_Solutions.md#case-study-2-online-banking-system--liskov-substitution-principle).

## Files
- [`BankAccount.java`](./src/banking/BankAccount.java), [`DepositableAccount.java`](./src/banking/DepositableAccount.java), [`WithdrawableAccount.java`](./src/banking/WithdrawableAccount.java), [`InterestBearingAccount.java`](./src/banking/InterestBearingAccount.java), [`MaturityBoundAccount.java`](./src/banking/MaturityBoundAccount.java) — LSP-compliant behavioral abstractions
- [`AbstractBankAccount.java`](./src/banking/AbstractBankAccount.java) — Shared identity, balance, and immutable ledger state
- [`SavingsAccount.java`](./src/banking/SavingsAccount.java), [`CurrentAccount.java`](./src/banking/CurrentAccount.java), [`FixedDepositAccount.java`](./src/banking/FixedDepositAccount.java) — Substitutable account types
- [`LspViolationDemo.java`](./src/banking/LspViolationDemo.java) — Demonstrates all 4 LSP violation signals
- [`LspVerificationTest.java`](./src/banking/LspVerificationTest.java) — Substitutability & LSP breakage verification suite

## Run
```powershell
javac -d out src/banking/*.java
java -cp out banking.LspVerificationTest
```

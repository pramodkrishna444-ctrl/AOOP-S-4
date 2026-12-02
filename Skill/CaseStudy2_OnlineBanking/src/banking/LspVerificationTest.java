package banking;

import java.util.List;

/**
 * Verifies Liskov Substitution Principle across the redesigned banking hierarchy
 * and demonstrates how the flawed hierarchy breaks calling code.
 */
public final class LspVerificationTest {

    public static void main(String[] args) {
        verifyBankAccountSubstitutability();
        verifyDepositableSubstitutability();
        verifyWithdrawableSubstitutability();
        verifyInterestBearingSubstitutability();
        demonstrateFlawedHierarchyFailure();
        System.out.println("All Case Study 2 LSP verification tests passed!");
    }

    private static void verifyBankAccountSubstitutability() {
        List<BankAccount> accounts = List.of(
                new SavingsAccount("SA-101", "Pramod", 5000, 1000, 0.04),
                new CurrentAccount("CA-201", "Pramod", 3000, 2000),
                new FixedDepositAccount("FD-301", "Pramod", 10000, 0.07)
        );
        double total = 0;
        for (BankAccount acc : accounts) {
            assertTrue(acc.getAccountNumber() != null && !acc.getAccountNumber().isBlank(), "Invalid account no");
            assertTrue(acc.getBalance() >= 0, "Negative initial balance");
            assertTrue(!acc.getLedger().isEmpty(), "Ledger should contain opening entry");
            total += acc.getBalance();
        }
        assertTrue(Math.abs(total - 18000.0) < 1e-6, "Unexpected total portfolio balance: " + total);
        System.out.println("[PASS] BankAccount substitutability verified for Savings, Current, FixedDeposit.");
    }

    private static void verifyDepositableSubstitutability() {
        List<DepositableAccount> depositables = List.of(
                new SavingsAccount("SA-102", "Asha", 2000, 500, 0.04),
                new CurrentAccount("CA-202", "Asha", 1000, 1500)
        );
        for (DepositableAccount acc : depositables) {
            double before = acc.getBalance();
            acc.deposit(750.0);
            assertTrue(Math.abs(acc.getBalance() - (before + 750.0)) < 1e-6,
                    "Deposit postcondition failed for " + acc.getClass().getSimpleName());
        }
        System.out.println("[PASS] DepositableAccount substitutability verified.");
    }

    private static void verifyWithdrawableSubstitutability() {
        List<WithdrawableAccount> withdrawables = List.of(
                new SavingsAccount("SA-103", "Ravi", 5000, 1000, 0.04),
                new CurrentAccount("CA-203", "Ravi", 2000, 3000)
        );
        for (WithdrawableAccount acc : withdrawables) {
            double available = acc.getAvailableFunds();
            assertTrue(available > 100, "Need >100 available for test");
            double before = acc.getBalance();
            // Any positive amount <= getAvailableFunds() MUST succeed without hidden preconditions!
            double amount = Math.min(250.0, available);
            acc.withdraw(amount);
            assertTrue(Math.abs(acc.getBalance() - (before - amount)) < 1e-6,
                    "Withdraw postcondition failed for " + acc.getClass().getSimpleName());
        }
        System.out.println("[PASS] WithdrawableAccount substitutability verified (no hidden preconditions).");
    }

    private static void verifyInterestBearingSubstitutability() {
        List<InterestBearingAccount> interestAccounts = List.of(
                new SavingsAccount("SA-104", "Neha", 12000, 1000, 0.06),
                new FixedDepositAccount("FD-304", "Neha", 12000, 0.08)
        );
        for (InterestBearingAccount acc : interestAccounts) {
            double before = acc.getBalance();
            double credited = acc.creditMonthlyInterest();
            assertTrue(credited > 0, "Expected positive monthly interest");
            assertTrue(Math.abs(acc.getBalance() - (before + credited)) < 1e-6,
                    "Interest postcondition failed for " + acc.getClass().getSimpleName());
        }
        System.out.println("[PASS] InterestBearingAccount substitutability verified.");
    }

    private static void demonstrateFlawedHierarchyFailure() {
        LspViolationDemo.FlawedBankAccount fd = new LspViolationDemo.FlawedFixedDepositAccount(10000);
        LspViolationDemo.FlawedBankAccount sa = new LspViolationDemo.FlawedSavingsAccount(1200);

        // 1. Direct caller without instanceof crashes on FD:
        boolean caughtUnexpected = false;
        try {
            fd.withdraw(100);
        } catch (UnsupportedOperationException ex) {
            caughtUnexpected = true;
        }
        assertTrue(caughtUnexpected, "Expected UnsupportedOperationException from flawed FD.");

        // 2. Caller with strengthened precondition fails on Savings even though 100 <= 1200:
        boolean caughtStrengthenedPre = false;
        try {
            LspViolationDemo.processAutomatedFee(sa, 100);
        } catch (IllegalArgumentException ex) {
            caughtStrengthenedPre = true;
        }
        assertTrue(caughtStrengthenedPre, "Expected strengthened precondition failure on flawed Savings.");

        // 3. instanceof workaround signal:
        String status = LspViolationDemo.processAutomatedFee(fd, 100);
        assertTrue(status.contains("instanceof"), "Expected instanceof workaround message.");
        System.out.println("[PASS] Demonstrated LSP breakage in flawed hierarchy (exceptions + strengthened pre + instanceof).");
    }

    private static void assertTrue(boolean condition, String msg) {
        if (!condition) {
            throw new AssertionError(msg);
        }
    }
}

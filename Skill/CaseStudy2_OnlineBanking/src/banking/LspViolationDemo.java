package banking;

/**
 * Demonstrates the four classic LSP violation signals in a flawed banking hierarchy
 * where {@code BankAccount} forces {@code withdraw()} and {@code applyInterest()} onto all subtypes.
 */
public final class LspViolationDemo {

    public static abstract class FlawedBankAccount {
        protected double balance;

        protected FlawedBankAccount(double balance) {
            this.balance = balance;
        }

        public double getBalance() {
            return balance;
        }

        /** Base contract promises: if amount > 0 && amount <= balance, balance decreases by amount. */
        public void withdraw(double amount) {
            if (amount <= 0 || amount > balance) {
                throw new IllegalArgumentException("Invalid withdrawal");
            }
            balance -= amount;
        }

        /** Base contract promises: monthly interest is credited when > 0 rate. */
        public void applyMonthlyInterest() {
            balance += balance * 0.003;
        }
    }

    /** Signal 1: Unexpected exception; Signal 2: Empty overridden method. */
    public static final class FlawedFixedDepositAccount extends FlawedBankAccount {
        public FlawedFixedDepositAccount(double balance) {
            super(balance);
        }

        @Override
        public void withdraw(double amount) {
            // Signal 1: Unexpected exception breaks any caller assuming withdraw() works when amount <= balance.
            throw new UnsupportedOperationException("Cannot withdraw from Fixed Deposit before maturity!");
        }
    }

    /** Signal 2: Silent no-op empty method; Signal 3: Strengthened precondition. */
    public static final class FlawedSavingsAccount extends FlawedBankAccount {
        public FlawedSavingsAccount(double balance) {
            super(balance);
        }

        @Override
        public void withdraw(double amount) {
            // Signal 3: Strengthened precondition (rejects valid base amounts < 500 or leaves < 1000).
            if (amount < 500) {
                throw new IllegalArgumentException("Minimum withdrawal is 500!");
            }
            if (balance - amount < 1000) {
                throw new IllegalStateException("Minimum balance 1000 violated!");
            }
            super.withdraw(amount);
        }
    }

    public static final class FlawedCurrentAccount extends FlawedBankAccount {
        public FlawedCurrentAccount(double balance) {
            super(balance);
        }

        @Override
        public void applyMonthlyInterest() {
            // Signal 2: Empty overridden method silently does nothing despite base contract promise.
        }
    }

    /**
     * Calling service written against FlawedBankAccount.
     * Fails at runtime on FlawedFixedDepositAccount and FlawedSavingsAccount,
     * forcing developers into Signal 4 (instanceof checks).
     */
    public static String processAutomatedFee(FlawedBankAccount account, double fee) {
        if (account instanceof FlawedFixedDepositAccount) {
            // Signal 4: instanceof check proves the abstraction is broken!
            return "SKIPPED via instanceof check (LSP broken)";
        }
        account.withdraw(fee);
        return "CHARGED " + fee;
    }
}

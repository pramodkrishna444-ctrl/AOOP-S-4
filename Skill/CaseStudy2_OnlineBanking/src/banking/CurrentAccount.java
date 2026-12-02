package banking;

/**
 * LSP-compliant Current Account.
 * Supports deposits and overdraft-backed withdrawals without pretending to earn interest.
 */
public final class CurrentAccount extends AbstractBankAccount
        implements DepositableAccount, WithdrawableAccount {
    private final double overdraftLimit;

    public CurrentAccount(String accountNumber, String holderName, double initialBalance, double overdraftLimit) {
        super(accountNumber, holderName, initialBalance);
        if (overdraftLimit < 0) {
            throw new IllegalArgumentException("Overdraft limit cannot be negative.");
        }
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public void deposit(double amount) {
        validatePositiveAmount(amount);
        balance += amount;
        record("DEPOSIT +" + amount);
    }

    @Override
    public double getAvailableFunds() {
        return balance + overdraftLimit;
    }

    @Override
    public void withdraw(double amount) {
        validatePositiveAmount(amount);
        if (amount > getAvailableFunds()) {
            throw new IllegalStateException("Exceeds balance + overdraft limit.");
        }
        balance -= amount;
        record("WITHDRAW -" + amount);
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }
}

package banking;

/**
 * LSP-compliant Savings Account.
 * Supports deposits, withdrawals (within available funds = balance - minimumBalance), and monthly interest.
 */
public final class SavingsAccount extends AbstractBankAccount
        implements DepositableAccount, WithdrawableAccount, InterestBearingAccount {
    private final double minimumBalance;
    private final double annualInterestRate;

    public SavingsAccount(String accountNumber, String holderName, double initialBalance,
                          double minimumBalance, double annualInterestRate) {
        super(accountNumber, holderName, initialBalance);
        if (minimumBalance < 0 || initialBalance < minimumBalance) {
            throw new IllegalArgumentException("Initial balance must be >= minimum balance.");
        }
        if (annualInterestRate < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative.");
        }
        this.minimumBalance = minimumBalance;
        this.annualInterestRate = annualInterestRate;
    }

    @Override
    public void deposit(double amount) {
        validatePositiveAmount(amount);
        balance += amount;
        record("DEPOSIT +" + amount);
    }

    @Override
    public double getAvailableFunds() {
        return Math.max(0.0, balance - minimumBalance);
    }

    @Override
    public void withdraw(double amount) {
        validatePositiveAmount(amount);
        if (amount > getAvailableFunds()) {
            throw new IllegalStateException("Insufficient available funds above minimum balance.");
        }
        balance -= amount;
        record("WITHDRAW -" + amount);
    }

    @Override
    public double getAnnualInterestRate() {
        return annualInterestRate;
    }

    @Override
    public double creditMonthlyInterest() {
        double interest = balance * (annualInterestRate / 12.0);
        balance += interest;
        record("INTEREST +" + interest);
        return interest;
    }
}

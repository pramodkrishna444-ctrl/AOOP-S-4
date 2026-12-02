package banking;

/**
 * LSP-compliant Fixed Deposit Account.
 * Does NOT implement {@link WithdrawableAccount} or {@link DepositableAccount},
 * eliminating unsupported-operation exceptions and instanceof workarounds.
 */
public final class FixedDepositAccount extends AbstractBankAccount
        implements InterestBearingAccount, MaturityBoundAccount {
    private final double annualInterestRate;
    private boolean matured;
    private boolean redeemed;

    public FixedDepositAccount(String accountNumber, String holderName,
                               double principal, double annualInterestRate) {
        super(accountNumber, holderName, principal);
        if (principal <= 0) {
            throw new IllegalArgumentException("Fixed deposit principal must be positive.");
        }
        if (annualInterestRate < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative.");
        }
        this.annualInterestRate = annualInterestRate;
        this.matured = false;
        this.redeemed = false;
    }

    @Override
    public double getAnnualInterestRate() {
        return annualInterestRate;
    }

    @Override
    public double creditMonthlyInterest() {
        if (redeemed) {
            return 0.0;
        }
        double interest = balance * (annualInterestRate / 12.0);
        balance += interest;
        record("FD_INTEREST +" + interest);
        return interest;
    }

    @Override
    public boolean isMatured() {
        return matured;
    }

    @Override
    public void markMatured() {
        this.matured = true;
        record("MATURED");
    }

    @Override
    public double redeemAtMaturity() {
        if (!matured) {
            throw new IllegalStateException("Fixed deposit has not matured yet.");
        }
        if (redeemed) {
            throw new IllegalStateException("Fixed deposit has already been redeemed.");
        }
        double payout = balance;
        balance = 0.0;
        redeemed = true;
        record("REDEEMED " + payout);
        return payout;
    }
}

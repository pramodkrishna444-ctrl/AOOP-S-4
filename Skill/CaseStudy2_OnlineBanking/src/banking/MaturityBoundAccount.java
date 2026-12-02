package banking;

/**
 * Capability interface for term-locked accounts redeemed upon maturity.
 */
public interface MaturityBoundAccount extends BankAccount {
    boolean isMatured();
    void markMatured();
    double redeemAtMaturity();
}

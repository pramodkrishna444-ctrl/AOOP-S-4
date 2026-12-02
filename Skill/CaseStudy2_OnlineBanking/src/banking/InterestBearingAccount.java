package banking;

/**
 * Capability interface for accounts that earn and credit periodic interest.
 *
 * <p>Contract:
 * Postcondition: {@code creditInterest() >= 0} and {@code getBalance() == old(getBalance()) + creditedAmount}.
 */
public interface InterestBearingAccount extends BankAccount {
    double getAnnualInterestRate();
    double creditMonthlyInterest();
}

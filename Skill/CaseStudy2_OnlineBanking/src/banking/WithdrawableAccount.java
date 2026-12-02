package banking;

/**
 * Capability interface for accounts supporting on-demand withdrawals.
 *
 * <p>Contract:
 * <ul>
 *   <li>Precondition: {@code amount > 0} and {@code amount <= getAvailableFunds()}</li>
 *   <li>Postcondition: {@code getBalance() == old(getBalance()) - amount}</li>
 *   <li>Subclasses must NOT add hidden restrictions beyond {@link #getAvailableFunds()}.</li>
 * </ul>
 */
public interface WithdrawableAccount extends BankAccount {
    double getAvailableFunds();
    void withdraw(double amount);
}

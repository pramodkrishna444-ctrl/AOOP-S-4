package banking;

/**
 * Capability interface for accounts that accept ongoing deposits.
 *
 * <p>Contract:
 * Precondition: {@code amount > 0}
 * Postcondition: {@code getBalance() == old(getBalance()) + amount}
 */
public interface DepositableAccount extends BankAccount {
    void deposit(double amount);
}

package banking;

import java.util.List;

/**
 * Root abstraction for all bank accounts.
 * Contains ONLY operations valid for every account subtype (Savings, Current, Fixed Deposit),
 * preserving Liskov Substitution Principle across the entire hierarchy.
 */
public interface BankAccount {
    String getAccountNumber();
    String getHolderName();
    double getBalance();
    List<String> getLedger();
}

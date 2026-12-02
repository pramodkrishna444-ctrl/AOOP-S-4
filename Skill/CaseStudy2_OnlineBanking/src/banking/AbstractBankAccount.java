package banking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Shared skeletal implementation storing common account identity, balance, and immutable ledger history.
 */
public abstract class AbstractBankAccount implements BankAccount {
    private final String accountNumber;
    private final String holderName;
    protected double balance;
    private final List<String> ledger = new ArrayList<>();

    protected AbstractBankAccount(String accountNumber, String holderName, double initialBalance) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Account number must be non-blank.");
        }
        if (holderName == null || holderName.isBlank()) {
            throw new IllegalArgumentException("Holder name must be non-blank.");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = initialBalance;
        record("OPENED with balance " + initialBalance);
    }

    protected final void record(String entry) {
        ledger.add(Objects.requireNonNull(entry));
    }

    protected final void validatePositiveAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be strictly positive.");
        }
    }

    @Override
    public String getAccountNumber() {
        return accountNumber;
    }

    @Override
    public String getHolderName() {
        return holderName;
    }

    @Override
    public double getBalance() {
        return balance;
    }

    @Override
    public List<String> getLedger() {
        return Collections.unmodifiableList(ledger);
    }
}

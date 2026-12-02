package hospital;

/**
 * OCP + Strategy Pattern: Pluggable billing calculation abstraction.
 * Adding a new billing mode requires a new implementation, zero edits to {@link BillingService}.
 */
public interface BillingStrategy {
    String getPlanName();
    double computePayableAmount(double baseCharges);
}

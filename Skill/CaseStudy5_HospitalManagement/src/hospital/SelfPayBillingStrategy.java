package hospital;

/**
 * Standard self-pay billing strategy (no discount).
 */
public final class SelfPayBillingStrategy implements BillingStrategy {
    @Override
    public String getPlanName() {
        return "SELF_PAY";
    }

    @Override
    public double computePayableAmount(double baseCharges) {
        if (baseCharges < 0) {
            throw new IllegalArgumentException("baseCharges cannot be negative.");
        }
        return baseCharges;
    }
}

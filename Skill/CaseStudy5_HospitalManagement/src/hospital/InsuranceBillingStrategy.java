package hospital;

/**
 * Insurance co-pay billing strategy (coverage ratio between 0 and 1).
 */
public final class InsuranceBillingStrategy implements BillingStrategy {
    private final double coverageRatio;

    public InsuranceBillingStrategy(double coverageRatio) {
        if (coverageRatio < 0 || coverageRatio > 1) {
            throw new IllegalArgumentException("coverageRatio must be in [0, 1].");
        }
        this.coverageRatio = coverageRatio;
    }

    @Override
    public String getPlanName() {
        return "INSURANCE(" + (int) (coverageRatio * 100) + "% covered)";
    }

    @Override
    public double computePayableAmount(double baseCharges) {
        if (baseCharges < 0) {
            throw new IllegalArgumentException("baseCharges cannot be negative.");
        }
        return baseCharges * (1.0 - coverageRatio);
    }
}

package payment;

/**
 * Fixed redesign of {@link DefectivePaymentProcessor} for Case Study 4 Question 5.
 * Inherits contract enforcement (validation, state transitions, refund bounds, null-safety)
 * from {@link AbstractPaymentProcessor} and supplies strict credential verification.
 */
public final class RedesignedPaymentProcessor extends AbstractPaymentProcessor {

    @Override
    protected String channelPrefix() {
        return "FIXED";
    }

    @Override
    protected String authorizeChannel(PaymentRequest request) {
        String cred = request.getPaymentCredential();
        if (cred.isBlank() || cred.endsWith("0000") || cred.equalsIgnoreCase("DECLINE")) {
            return "Credential rejected by gateway validation.";
        }
        return null;
    }
}

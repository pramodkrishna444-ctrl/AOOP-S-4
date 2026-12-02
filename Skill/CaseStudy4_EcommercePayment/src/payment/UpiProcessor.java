package payment;

import java.math.BigDecimal;

/**
 * UPI implementation of {@link PaymentProcessor}.
 */
public final class UpiProcessor extends AbstractPaymentProcessor {
    private static final BigDecimal UPI_CAP = new BigDecimal("100000.00");

    @Override
    protected String channelPrefix() {
        return "UPI";
    }

    @Override
    protected String authorizeChannel(PaymentRequest request) {
        String vpa = request.getPaymentCredential();
        if (!vpa.contains("@") || vpa.startsWith("@") || vpa.endsWith("@")) {
            return "Invalid UPI VPA format.";
        }
        if (vpa.startsWith("blocked@")) {
            return "UPI handle is blocked.";
        }
        if (request.getAmount().compareTo(UPI_CAP) > 0) {
            return "Amount exceeds UPI per-transaction cap.";
        }
        return null;
    }
}

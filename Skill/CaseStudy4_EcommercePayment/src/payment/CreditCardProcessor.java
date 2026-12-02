package payment;

import java.math.BigDecimal;

/**
 * Credit Card implementation of {@link PaymentProcessor}.
 */
public final class CreditCardProcessor extends AbstractPaymentProcessor {
    private static final BigDecimal MAX_SINGLE_TXN = new BigDecimal("200000.00");

    @Override
    protected String channelPrefix() {
        return "CC";
    }

    @Override
    protected String authorizeChannel(PaymentRequest request) {
        String card = request.getPaymentCredential();
        if (card.length() < 12 || !card.chars().allMatch(Character::isDigit)) {
            return "Invalid card credential format.";
        }
        if (card.endsWith("0000")) {
            return "Card declined by issuer.";
        }
        if (request.getAmount().compareTo(MAX_SINGLE_TXN) > 0) {
            return "Amount exceeds Credit Card limit.";
        }
        return null;
    }
}

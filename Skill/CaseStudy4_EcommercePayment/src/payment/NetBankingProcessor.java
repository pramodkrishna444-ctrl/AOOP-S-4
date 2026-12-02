package payment;

/**
 * Net Banking implementation of {@link PaymentProcessor}.
 */
public final class NetBankingProcessor extends AbstractPaymentProcessor {

    @Override
    protected String channelPrefix() {
        return "NB";
    }

    @Override
    protected String authorizeChannel(PaymentRequest request) {
        String bankCode = request.getPaymentCredential();
        if (bankCode.isBlank() || bankCode.equalsIgnoreCase("BANK-DOWN")) {
            return "NetBanking bank gateway unavailable or invalid code.";
        }
        return null;
    }
}

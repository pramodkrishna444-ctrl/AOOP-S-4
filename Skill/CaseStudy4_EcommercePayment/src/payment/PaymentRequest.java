package payment;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Immutable payment request submitted to a {@link PaymentProcessor}.
 */
public final class PaymentRequest {
    private final String orderId;
    private final BigDecimal amount;
    private final String currency;
    private final String paymentCredential;

    public PaymentRequest(String orderId, BigDecimal amount, String currency, String paymentCredential) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("orderId must be non-blank.");
        }
        this.orderId = orderId;
        this.amount = Objects.requireNonNull(amount, "amount must not be null.");
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("currency must be non-blank.");
        }
        this.currency = currency.trim().toUpperCase();
        this.paymentCredential = paymentCredential == null ? "" : paymentCredential.trim();
    }

    public String getOrderId() { return orderId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getPaymentCredential() { return paymentCredential; }
}

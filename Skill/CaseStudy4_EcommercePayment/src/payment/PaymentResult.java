package payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Immutable payment result returned by {@link PaymentProcessor#processPayment(PaymentRequest)}.
 */
public final class PaymentResult {
    private final String transactionId;
    private final String orderId;
    private final BigDecimal processedAmount;
    private final PaymentStatus status;
    private final String message;
    private final Instant timestamp;

    public PaymentResult(String transactionId, String orderId, BigDecimal processedAmount,
                         PaymentStatus status, String message, Instant timestamp) {
        this.transactionId = Objects.requireNonNull(transactionId, "transactionId must not be null.");
        this.orderId = Objects.requireNonNull(orderId, "orderId must not be null.");
        this.processedAmount = Objects.requireNonNull(processedAmount, "processedAmount must not be null.");
        this.status = Objects.requireNonNull(status, "status must not be null.");
        this.message = Objects.requireNonNull(message, "message must not be null.");
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp must not be null.");
    }

    public String getTransactionId() { return transactionId; }
    public String getOrderId() { return orderId; }
    public BigDecimal getProcessedAmount() { return processedAmount; }
    public PaymentStatus getStatus() { return status; }
    public String getMessage() { return message; }
    public Instant getTimestamp() { return timestamp; }
}

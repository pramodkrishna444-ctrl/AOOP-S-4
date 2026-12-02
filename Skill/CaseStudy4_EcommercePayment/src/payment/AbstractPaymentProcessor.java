package payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Shared contract-enforcing base class for {@link PaymentProcessor} implementations.
 * Centralizes validation, status transitions, refund accounting, and failure atomicity.
 */
public abstract class AbstractPaymentProcessor implements PaymentProcessor {

    private static final class TransactionRecord {
        final String orderId;
        final BigDecimal capturedAmount;
        BigDecimal refundedAmount;
        PaymentStatus status;

        TransactionRecord(String orderId, BigDecimal capturedAmount, PaymentStatus status) {
            this.orderId = orderId;
            this.capturedAmount = capturedAmount;
            this.refundedAmount = BigDecimal.ZERO;
            this.status = status;
        }
    }

    private final Map<String, TransactionRecord> ledger = new LinkedHashMap<>();

    @Override
    public final synchronized PaymentResult processPayment(PaymentRequest request) {
        Objects.requireNonNull(request, "PaymentRequest must not be null.");
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be strictly positive.");
        }

        String txnId = channelPrefix() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String failureReason = authorizeChannel(request);
        if (failureReason != null) {
            ledger.put(txnId, new TransactionRecord(request.getOrderId(), BigDecimal.ZERO, PaymentStatus.FAILED));
            return new PaymentResult(txnId, request.getOrderId(), BigDecimal.ZERO,
                    PaymentStatus.FAILED, failureReason, Instant.now());
        }

        ledger.put(txnId, new TransactionRecord(request.getOrderId(), request.getAmount(), PaymentStatus.SUCCESS));
        return new PaymentResult(txnId, request.getOrderId(), request.getAmount(),
                PaymentStatus.SUCCESS, "Authorized via " + channelPrefix(), Instant.now());
    }

    @Override
    public final synchronized PaymentResult refund(String transactionId, BigDecimal amount) {
        if (transactionId == null) {
            throw new NullPointerException("transactionId must not be null.");
        }
        if (transactionId.isBlank()) {
            throw new IllegalArgumentException("transactionId must not be blank.");
        }
        Objects.requireNonNull(amount, "Refund amount must not be null.");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Refund amount must be strictly positive.");
        }

        TransactionRecord record = ledger.get(transactionId);
        if (record == null) {
            throw new IllegalArgumentException("Unknown transactionId: " + transactionId);
        }
        if (record.status == PaymentStatus.FAILED) {
            throw new IllegalStateException("Cannot refund a FAILED transaction.");
        }
        if (record.status == PaymentStatus.REFUNDED) {
            throw new IllegalStateException("Transaction is already fully REFUNDED.");
        }

        BigDecimal remaining = record.capturedAmount.subtract(record.refundedAmount);
        if (amount.compareTo(remaining) > 0) {
            throw new IllegalStateException("Refund " + amount + " exceeds remaining refundable " + remaining);
        }

        record.refundedAmount = record.refundedAmount.add(amount);
        if (record.refundedAmount.compareTo(record.capturedAmount) == 0) {
            record.status = PaymentStatus.REFUNDED;
        }

        return new PaymentResult(transactionId, record.orderId, amount,
                record.status, "Refund processed", Instant.now());
    }

    @Override
    public final synchronized Optional<PaymentStatus> getStatus(String transactionId) {
        if (transactionId == null || transactionId.isBlank()) {
            throw new IllegalArgumentException("transactionId must be non-blank.");
        }
        TransactionRecord rec = ledger.get(transactionId);
        return rec == null ? Optional.empty() : Optional.of(rec.status);
    }

    protected abstract String channelPrefix();

    /**
     * Channel-specific authorization check.
     *
     * @return {@code null} if authorized, or a non-blank decline reason if authorization fails.
     */
    protected abstract String authorizeChannel(PaymentRequest request);
}

package payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Intentionally defective payment processor for Case Study 4 Question 5 (Design Autopsy).
 *
 * <p>Contains five deliberate contract defects:
 * <ol>
 *   <li>Accepts zero/negative amounts instead of throwing {@link IllegalArgumentException}.</li>
 *   <li>Returns {@link PaymentStatus#SUCCESS} even when payment credential is declined/empty,
 *       and records full amount when nothing should be captured.</li>
 *   <li>Returns {@code null} from {@link #refund} on unknown IDs instead of throwing.</li>
 *   <li>Permits refunding more than the captured amount and refunding {@link PaymentStatus#FAILED} payments.</li>
 *   <li>Throws {@link NullPointerException} in {@link #getStatus(String)} on unknown transaction IDs.</li>
 * </ol>
 */
public final class DefectivePaymentProcessor implements PaymentProcessor {
    private final Map<String, PaymentStatus> statuses = new HashMap<>();
    private int counter = 1;

    @Override
    public PaymentResult processPayment(PaymentRequest request) {
        // Defect 1: Never checks request != null or amount > 0!
        String txnId = "DEF-" + (counter++);
        // Defect 2: Always marks SUCCESS regardless of credential validity!
        statuses.put(txnId, PaymentStatus.SUCCESS);
        return new PaymentResult(txnId, request.getOrderId(), request.getAmount(),
                PaymentStatus.SUCCESS, "Approved blindly", Instant.now());
    }

    @Override
    public PaymentResult refund(String transactionId, BigDecimal amount) {
        // Defect 3: Returns null if unknown instead of throwing IllegalArgumentException!
        if (!statuses.containsKey(transactionId)) {
            return null;
        }
        // Defect 4: Never checks amount > 0, captured bounds, or already-refunded state!
        statuses.put(transactionId, PaymentStatus.REFUNDED);
        return new PaymentResult(transactionId, "UNKNOWN", amount,
                PaymentStatus.REFUNDED, "Blind refund", Instant.now());
    }

    @Override
    public Optional<PaymentStatus> getStatus(String transactionId) {
        // Defect 5: .toString() on null map lookup throws NullPointerException on unknown IDs!
        PaymentStatus status = statuses.get(transactionId);
        return Optional.of(PaymentStatus.valueOf(status.toString()));
    }
}

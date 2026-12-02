package payment;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Design-by-Contract interface for e-commerce payment channels (Credit Card, UPI, Net Banking).
 *
 * <p><b>Class Invariants:</b>
 * <ul>
 *   <li><b>INV-1 (Non-Negative Settled Ledger):</b> For every stored transaction {@code t},
 *       {@code 0 <= refundedAmount(t) <= capturedAmount(t)}.</li>
 *   <li><b>INV-2 (Status Consistency):</b> Only {@link PaymentStatus#SUCCESS} transactions may transition
 *       to {@link PaymentStatus#REFUNDED}; {@link PaymentStatus#FAILED} transactions capture zero funds.</li>
 *   <li><b>INV-3 (Unique Transaction IDs):</b> Each {@code processPayment} call produces a unique non-blank
 *       {@code transactionId} tracked consistently by {@link #getStatus(String)}.</li>
 * </ul>
 */
public interface PaymentProcessor {

    /**
     * Processes a customer payment request.
     *
     * <p><b>Preconditions:</b>
     * <ul>
     *   <li>{@code request != null}</li>
     *   <li>{@code request.getAmount().compareTo(BigDecimal.ZERO) > 0}</li>
     * </ul>
     *
     * <p><b>Postconditions:</b>
     * <ul>
     *   <li>Return value is never {@code null}.</li>
     *   <li>{@code result.getStatus()} is either {@code SUCCESS} or {@code FAILED} (never {@code REFUNDED}).</li>
     *   <li>If {@code SUCCESS}: {@code result.getProcessedAmount().compareTo(request.getAmount()) == 0}
     *       and {@code getStatus(result.getTransactionId()).orElseThrow() == PaymentStatus.SUCCESS}.</li>
     *   <li>If {@code FAILED}: {@code result.getProcessedAmount().compareTo(BigDecimal.ZERO) == 0}
     *       and no funds are captured.</li>
     * </ul>
     *
     * @throws NullPointerException     if {@code request} is {@code null}
     * @throws IllegalArgumentException if {@code request.getAmount() <= 0}
     */
    PaymentResult processPayment(PaymentRequest request);

    /**
     * Refunds up to the captured amount of a previously succeeded transaction.
     *
     * <p><b>Preconditions:</b>
     * <ul>
     *   <li>{@code transactionId != null && !transactionId.isBlank()}</li>
     *   <li>{@code amount != null && amount.compareTo(BigDecimal.ZERO) > 0}</li>
     *   <li>Transaction exists in {@link PaymentStatus#SUCCESS} state and
     *       {@code amount <= remainingRefundableAmount(transactionId)}.</li>
     * </ul>
     *
     * <p><b>Postconditions:</b>
     * <ul>
     *   <li>Returns non-null {@link PaymentResult} with {@code status == REFUNDED} when full amount is refunded
     *       or {@code SUCCESS} when partial balance remains.</li>
     *   <li>Total refunded never exceeds originally captured amount.</li>
     * </ul>
     *
     * @throws NullPointerException     if {@code transactionId} or {@code amount} is {@code null}
     * @throws IllegalArgumentException if {@code transactionId} is blank, unknown, or {@code amount <= 0}
     * @throws IllegalStateException    if transaction is {@code FAILED}, already fully {@code REFUNDED},
     *                                  or {@code amount} exceeds remaining refundable amount
     */
    PaymentResult refund(String transactionId, BigDecimal amount);

    /**
     * Queries the current status of a transaction without throwing on unknown IDs.
     *
     * @param transactionId non-blank transaction identifier
     * @return {@link Optional} status, or empty if unknown
     * @throws IllegalArgumentException if {@code transactionId} is {@code null} or blank
     */
    Optional<PaymentStatus> getStatus(String transactionId);
}

package m4ecommerce;

/**
 * Segregated ISP interface only for payment methods that support instant automated refunds.
 */
public interface RefundablePayment extends PaymentMethod {
    boolean refund(String transactionId, double amount);
}

package m4ecommerce;

/**
 * ISP + LSP payment abstraction (3 independent payment methods compose with 4 delivery services).
 */
public interface PaymentMethod {
    String getMethodName();
    boolean pay(double amount);
}

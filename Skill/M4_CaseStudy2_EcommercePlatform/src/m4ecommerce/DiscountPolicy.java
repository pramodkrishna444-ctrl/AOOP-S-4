package m4ecommerce;

/**
 * LSP-compliant discount contract: output is always bounded in {@code [0, subtotal]}.
 */
public interface DiscountPolicy {
    String getCode();
    double applyDiscount(double subtotal);
}

package m4ecommerce;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Builder Pattern + Composition: builds a validated immutable {@link Order}
 * composing orthogonal {@link PaymentMethod}, {@link DeliveryService}, and {@link DiscountPolicy}.
 */
public final class Order {
    private final String orderId;
    private final List<Product> items;
    private final String shippingAddress;
    private final PaymentMethod paymentMethod;
    private final DeliveryService deliveryService;
    private final DiscountPolicy discountPolicy;

    private Order(Builder builder) {
        this.orderId = builder.orderId;
        this.items = List.copyOf(builder.items);
        this.shippingAddress = builder.shippingAddress;
        this.paymentMethod = builder.paymentMethod;
        this.deliveryService = builder.deliveryService;
        this.discountPolicy = builder.discountPolicy;
    }

    public String getOrderId() { return orderId; }
    public List<Product> getItems() { return items; }
    public String getShippingAddress() { return shippingAddress; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public DeliveryService getDeliveryService() { return deliveryService; }
    public DiscountPolicy getDiscountPolicy() { return discountPolicy; }

    public double subtotal() {
        return items.stream().mapToDouble(Product::unitPrice).sum();
    }

    public String checkout(RegionalCommerceFactory regionalFactory) {
        double discounted = discountPolicy.applyDiscount(subtotal());
        if (discounted < 0 || discounted > subtotal()) {
            throw new IllegalStateException("DiscountPolicy violated LSP bounds.");
        }
        double tax = regionalFactory.createTaxCalculator().computeTax(discounted);
        double shipping = deliveryService.shippingCost(discounted);
        double grandTotal = discounted + tax + shipping;
        if (!paymentMethod.pay(grandTotal)) {
            throw new IllegalStateException("Payment failed for order " + orderId);
        }
        String tracking = deliveryService.scheduleDelivery(orderId, shippingAddress);
        String invoice = regionalFactory.createInvoiceFormatter().formatInvoice(orderId, grandTotal);
        return invoice + " | " + tracking;
    }

    public static final class Builder {
        private final String orderId;
        private final List<Product> items = new ArrayList<>();
        private String shippingAddress;
        private PaymentMethod paymentMethod;
        private DeliveryService deliveryService;
        private DiscountPolicy discountPolicy = new DiscountPolicy() {
            @Override public String getCode() { return "NONE"; }
            @Override public double applyDiscount(double subtotal) { return subtotal; }
        };

        public Builder(String orderId) {
            if (orderId == null || orderId.isBlank()) {
                throw new IllegalArgumentException("orderId must be non-blank.");
            }
            this.orderId = orderId;
        }

        public Builder addItem(Product product) {
            items.add(Objects.requireNonNull(product));
            return this;
        }

        public Builder shippingAddress(String address) {
            if (address == null || address.isBlank()) {
                throw new IllegalArgumentException("shippingAddress must be non-blank.");
            }
            this.shippingAddress = address;
            return this;
        }

        public Builder paymentMethod(PaymentMethod paymentMethod) {
            this.paymentMethod = Objects.requireNonNull(paymentMethod);
            return this;
        }

        public Builder deliveryService(DeliveryService deliveryService) {
            this.deliveryService = Objects.requireNonNull(deliveryService);
            return this;
        }

        public Builder discountPolicy(DiscountPolicy discountPolicy) {
            this.discountPolicy = Objects.requireNonNull(discountPolicy);
            return this;
        }

        public Order build() {
            if (items.isEmpty()) {
                throw new IllegalStateException("Order must contain at least one item.");
            }
            Objects.requireNonNull(shippingAddress, "shippingAddress is required.");
            Objects.requireNonNull(paymentMethod, "paymentMethod is required.");
            Objects.requireNonNull(deliveryService, "deliveryService is required.");
            return new Order(this);
        }
    }
}

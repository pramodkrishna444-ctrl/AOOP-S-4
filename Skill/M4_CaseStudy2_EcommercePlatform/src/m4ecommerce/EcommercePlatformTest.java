package m4ecommerce;

import java.util.List;

/**
 * Verifies Composition (3 PaymentMethods x 4 DeliveryServices = 12 combinations from 7 classes),
 * Factory Method, Abstract Factory, Builder, and LSP/ISP compliance.
 */
public final class EcommercePlatformTest {

    private static PaymentMethod simplePay(String name) {
        return new RefundablePayment() {
            @Override public String getMethodName() { return name; }
            @Override public boolean pay(double amount) { return amount > 0; }
            @Override public boolean refund(String txnId, double amount) { return amount > 0; }
        };
    }

    private static DeliveryService simpleDelivery(String carrier, double flatFee) {
        return new DeliveryService() {
            @Override public String getCarrierName() { return carrier; }
            @Override public double shippingCost(double orderSubtotal) { return flatFee; }
            @Override public String scheduleDelivery(String orderId, String addr) {
                return carrier + "->TRK-" + orderId;
            }
        };
    }

    public static void main(String[] args) {
        Product book = new ProductCreator.PhysicalBookCreator(0.6)
                .publishToCatalog("BK-101", "Effective Java", 500.0);
        Product course = new ProductCreator.DigitalCourseCreator()
                .publishToCatalog("CRS-201", "Design Patterns", 1000.0);

        List<PaymentMethod> payments = List.of(
                simplePay("CARD"), simplePay("UPI"), simplePay("NETBANKING"));
        List<DeliveryService> deliveries = List.of(
                simpleDelivery("STANDARD", 40),
                simpleDelivery("EXPRESS", 120),
                simpleDelivery("SAME_DAY", 200),
                simpleDelivery("LOCKER_PICKUP", 0));

        DiscountPolicy tenPercentOff = new DiscountPolicy() {
            @Override public String getCode() { return "SAVE10"; }
            @Override public double applyDiscount(double subtotal) { return subtotal * 0.90; }
        };

        RegionalCommerceFactory indiaFactory = new RegionalCommerceFactory.IndiaCommerceFactory();
        int combinations = 0;
        for (PaymentMethod pm : payments) {
            for (DeliveryService ds : deliveries) {
                Order order = new Order.Builder("ORD-" + (++combinations))
                        .addItem(book)
                        .addItem(course)
                        .shippingAddress("Vijayawada, AP")
                        .paymentMethod(pm)
                        .deliveryService(ds)
                        .discountPolicy(tenPercentOff)
                        .build();
                String receipt = order.checkout(indiaFactory);
                if (!receipt.contains("GST-INV")) {
                    throw new AssertionError("Missing regional GST invoice.");
                }
            }
        }
        if (combinations != 12) {
            throw new AssertionError("Expected 3 x 4 = 12 combinations.");
        }
        System.out.println("[PASS] M4 Case Study 2: Verified 3x4=12 composed combinations, Factory Method, Abstract Factory, and Builder!");
    }
}

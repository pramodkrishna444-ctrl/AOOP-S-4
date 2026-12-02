package m4ecommerce;

/**
 * ISP delivery service interface (4 delivery options compose orthogonally with 3 payment methods).
 */
public interface DeliveryService {
    String getCarrierName();
    double shippingCost(double orderSubtotal);
    String scheduleDelivery(String orderId, String address);
}

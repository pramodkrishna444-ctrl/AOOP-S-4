package m4ecommerce;

/**
 * Product entity and Factory Method hierarchy.
 */
public sealed interface Product permits PhysicalProduct, DigitalProduct {
    String sku();
    String name();
    double unitPrice();
}

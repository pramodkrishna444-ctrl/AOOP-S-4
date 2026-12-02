package m4ecommerce;

public record PhysicalProduct(String sku, String name, double unitPrice, double weightKg) implements Product {}

package m4ecommerce;

public record DigitalProduct(String sku, String name, double unitPrice, String downloadUrl) implements Product {}

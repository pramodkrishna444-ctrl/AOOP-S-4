package m4ecommerce;

/**
 * Factory Method pattern: subclasses decide which {@link Product} implementation to instantiate,
 * while {@link #publishToCatalog} enforces shared pricing/validation steps.
 */
public abstract class ProductCreator {
    public final Product publishToCatalog(String sku, String name, double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Product price must be positive.");
        }
        return createProduct(sku, name, price);
    }

    protected abstract Product createProduct(String sku, String name, double price);

    public static final class PhysicalBookCreator extends ProductCreator {
        private final double defaultWeightKg;

        public PhysicalBookCreator(double defaultWeightKg) {
            this.defaultWeightKg = defaultWeightKg;
        }

        @Override
        protected Product createProduct(String sku, String name, double price) {
            return new PhysicalProduct(sku, name, price, defaultWeightKg);
        }
    }

    public static final class DigitalCourseCreator extends ProductCreator {
        @Override
        protected Product createProduct(String sku, String name, double price) {
            return new DigitalProduct(sku, name, price, "https://cdn.shop.local/dl/" + sku);
        }
    }
}

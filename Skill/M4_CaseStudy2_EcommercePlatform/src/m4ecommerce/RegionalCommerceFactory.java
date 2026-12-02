package m4ecommerce;

/**
 * Abstract Factory pattern: produces a coordinated regional family of tax rules,
 * invoice formatting, and shipping label formatting so incompatible regional parts cannot mix.
 */
public interface RegionalCommerceFactory {
    interface TaxCalculator {
        double computeTax(double discountedSubtotal);
    }

    interface InvoiceFormatter {
        String formatInvoice(String orderId, double total);
    }

    TaxCalculator createTaxCalculator();
    InvoiceFormatter createInvoiceFormatter();

    final class IndiaCommerceFactory implements RegionalCommerceFactory {
        @Override
        public TaxCalculator createTaxCalculator() {
            return subtotal -> subtotal * 0.18; // 18% GST
        }

        @Override
        public InvoiceFormatter createInvoiceFormatter() {
            return (id, total) -> String.format("GST-INV[%s] INR %.2f", id, total);
        }
    }

    final class EuCommerceFactory implements RegionalCommerceFactory {
        @Override
        public TaxCalculator createTaxCalculator() {
            return subtotal -> subtotal * 0.20; // 20% VAT
        }

        @Override
        public InvoiceFormatter createInvoiceFormatter() {
            return (id, total) -> String.format("VAT-INV[%s] EUR %.2f", id, total);
        }
    }
}

package payment;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.math.BigDecimal;

/**
 * Reusable Contract-Testing Suite for {@link PaymentProcessor}.
 * Executes identical contract assertions across Credit Card, UPI, Net Banking,
 * and catches all violations in {@link DefectivePaymentProcessor}.
 */
public final class PaymentProcessorContractTest {

    private record ProcessorCase(
            String name,
            Supplier<PaymentProcessor> factory,
            String validCredential,
            String declinedCredential,
            boolean expectAllPass) {}

    public static void main(String[] args) {
        List<ProcessorCase> cases = List.of(
                new ProcessorCase("CreditCardProcessor", CreditCardProcessor::new,
                        "4111111111111111", "4111111111110000", true),
                new ProcessorCase("UpiProcessor", UpiProcessor::new,
                        "pramod@oksbi", "blocked@oksbi", true),
                new ProcessorCase("NetBankingProcessor", NetBankingProcessor::new,
                        "HDFC001", "BANK-DOWN", true),
                new ProcessorCase("RedesignedPaymentProcessor", RedesignedPaymentProcessor::new,
                        "TOKEN-VALID", "DECLINE", true),
                new ProcessorCase("DefectivePaymentProcessor (Autopsy)", DefectivePaymentProcessor::new,
                        "4111111111111111", "4111111111110000", false)
        );

        for (ProcessorCase pc : cases) {
            runContractSuite(pc);
        }
    }

    private static void runContractSuite(ProcessorCase pc) {
        int passed = 0;
        int failed = 0;
        List<String> failures = new ArrayList<>();

        List<Runnable> tests = List.of(
                () -> testRejectsNullAndNonPositiveAmounts(pc.factory().get(), pc.validCredential()),
                () -> testSuccessPostconditionAndStatusTracking(pc.factory().get(), pc.validCredential()),
                () -> testDeclinedPaymentCapturesZeroAndCannotRefund(pc.factory().get(), pc.declinedCredential()),
                () -> testPartialAndFullRefundBoundsEnforced(pc.factory().get(), pc.validCredential()),
                () -> testUnknownTransactionIdHandling(pc.factory().get())
        );

        String[] labels = {
                "Precondition: rejects null request and amount <= 0",
                "Postcondition: valid payment captures exact amount and tracks SUCCESS",
                "INV-2: declined credential returns FAILED with 0 captured and blocks refund",
                "INV-1: partial + full refund within bounds; over-refund & double-refund rejected",
                "Status/Refund safety: unknown ID returns empty Optional and refund throws"
        };

        for (int i = 0; i < tests.size(); i++) {
            try {
                tests.get(i).run();
                passed++;
            } catch (AssertionError | RuntimeException ex) {
                failed++;
                failures.add("  [VIOLATION] " + labels[i] + " -> " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
            }
        }

        System.out.printf("[%s] Passed: %d/%d, Failed: %d%n", pc.name(), passed, tests.size(), failed);
        for (String f : failures) {
            System.out.println(f);
        }

        if (pc.expectAllPass() && failed > 0) {
            throw new AssertionError(pc.name() + " failed contract tests!");
        }
        if (!pc.expectAllPass() && failed == 0) {
            throw new AssertionError("Defective processor passed unexpectedly!");
        }
    }

    private static void testRejectsNullAndNonPositiveAmounts(PaymentProcessor processor, String cred) {
        try {
            processor.processPayment(null);
            throw new AssertionError("Accepted null request.");
        } catch (NullPointerException expected) {
            // ok
        }
        for (String bad : List.of("0.00", "-50.00")) {
            try {
                processor.processPayment(new PaymentRequest("ORD-BAD", new BigDecimal(bad), "INR", cred));
                throw new AssertionError("Accepted non-positive amount: " + bad);
            } catch (IllegalArgumentException expected) {
                // ok
            }
        }
    }

    private static void testSuccessPostconditionAndStatusTracking(PaymentProcessor processor, String cred) {
        BigDecimal amt = new BigDecimal("1499.50");
        PaymentResult res = processor.processPayment(new PaymentRequest("ORD-100", amt, "INR", cred));
        assertTrue(res != null, "processPayment returned null.");
        assertTrue(res.getStatus() == PaymentStatus.SUCCESS, "Expected SUCCESS for valid credential.");
        assertTrue(res.getProcessedAmount().compareTo(amt) == 0, "Processed amount mismatch.");
        assertTrue(processor.getStatus(res.getTransactionId()).orElse(null) == PaymentStatus.SUCCESS,
                "getStatus did not match SUCCESS.");
    }

    private static void testDeclinedPaymentCapturesZeroAndCannotRefund(PaymentProcessor processor, String badCred) {
        PaymentResult res = processor.processPayment(
                new PaymentRequest("ORD-DECL", new BigDecimal("500.00"), "INR", badCred));
        assertTrue(res != null, "Returned null on declined payment.");
        assertTrue(res.getStatus() == PaymentStatus.FAILED, "Declined credential returned " + res.getStatus());
        assertTrue(res.getProcessedAmount().compareTo(BigDecimal.ZERO) == 0, "Declined payment captured non-zero amount.");

        try {
            processor.refund(res.getTransactionId(), new BigDecimal("100.00"));
            throw new AssertionError("Allowed refunding a FAILED payment.");
        } catch (IllegalStateException expected) {
            // ok
        }
    }

    private static void testPartialAndFullRefundBoundsEnforced(PaymentProcessor processor, String cred) {
        PaymentResult res = processor.processPayment(
                new PaymentRequest("ORD-REF", new BigDecimal("1000.00"), "INR", cred));
        PaymentResult part = processor.refund(res.getTransactionId(), new BigDecimal("400.00"));
        assertTrue(part != null && part.getStatus() == PaymentStatus.SUCCESS,
                "Partial refund should leave status SUCCESS.");

        try {
            processor.refund(res.getTransactionId(), new BigDecimal("700.00"));
            throw new AssertionError("Allowed over-refund beyond remaining 600.00.");
        } catch (IllegalStateException expected) {
            // ok
        }

        PaymentResult full = processor.refund(res.getTransactionId(), new BigDecimal("600.00"));
        assertTrue(full != null && full.getStatus() == PaymentStatus.REFUNDED,
                "Final partial refund should transition status to REFUNDED.");

        try {
            processor.refund(res.getTransactionId(), new BigDecimal("1.00"));
            throw new AssertionError("Allowed refund after already REFUNDED.");
        } catch (IllegalStateException expected) {
            // ok
        }
    }

    private static void testUnknownTransactionIdHandling(PaymentProcessor processor) {
        Optional<PaymentStatus> status = processor.getStatus("UNKNOWN-TXN-999");
        assertTrue(status.isEmpty(), "Expected empty Optional for unknown transactionId.");

        try {
            processor.refund("UNKNOWN-TXN-999", new BigDecimal("10.00"));
            throw new AssertionError("Expected IllegalArgumentException on unknown refund ID.");
        } catch (IllegalArgumentException expected) {
            // ok
        }
    }

    private static void assertTrue(boolean condition, String msg) {
        if (!condition) {
            throw new AssertionError(msg);
        }
    }
}

package m4banking;

import java.util.List;

/**
 * Decorator & Proxy transaction-processing stack demonstrating how decorator ordering changes behaviour.
 */
public interface TransactionHandler {
    String handle(String accountId, double amount, String authToken);

    final class CoreGatewayHandler implements TransactionHandler {
        private final PaymentGatewayPort gateway;
        private int attempts = 0;

        public CoreGatewayHandler(PaymentGatewayPort gateway) {
            this.gateway = gateway;
        }

        @Override
        public String handle(String accountId, double amount, String authToken) {
            attempts++;
            // Simulate transient first-attempt failure for "FLAKY" accounts to illustrate RetryDecorator.
            if ("FLAKY".equals(accountId) && attempts == 1) {
                throw new IllegalStateException("Transient gateway timeout");
            }
            PaymentGatewayPort.GatewayReceipt receipt = gateway.charge(accountId, amount);
            return receipt.gatewayName() + ":" + receipt.referenceId();
        }
    }

    /** Protection Proxy: enforces authorization before delegating to real subject. */
    final class SecurityProtectionProxy implements TransactionHandler {
        private final TransactionHandler target;

        public SecurityProtectionProxy(TransactionHandler target) {
            this.target = target;
        }

        @Override
        public String handle(String accountId, double amount, String authToken) {
            if (!"VALID-TOKEN".equals(authToken)) {
                throw new SecurityException("Unauthorized transaction attempt.");
            }
            return target.handle(accountId, amount, authToken);
        }
    }

    /** Retry Decorator: retries transient IllegalStateException up to maxAttempts. */
    final class RetryDecorator implements TransactionHandler {
        private final TransactionHandler next;
        private final int maxAttempts;

        public RetryDecorator(TransactionHandler next, int maxAttempts) {
            this.next = next;
            this.maxAttempts = maxAttempts;
        }

        @Override
        public String handle(String accountId, double amount, String authToken) {
            RuntimeException last = null;
            for (int i = 1; i <= maxAttempts; i++) {
                try {
                    return next.handle(accountId, amount, authToken);
                } catch (IllegalStateException ex) {
                    last = ex;
                }
            }
            throw last;
        }
    }

    /** Logging Decorator: records each invocation into an audit list. */
    final class AuditLoggingDecorator implements TransactionHandler {
        private final TransactionHandler next;
        private final List<String> auditLog;

        public AuditLoggingDecorator(TransactionHandler next, List<String> auditLog) {
            this.next = next;
            this.auditLog = auditLog;
        }

        @Override
        public String handle(String accountId, double amount, String authToken) {
            auditLog.add("ATTEMPT:" + accountId);
            String result = next.handle(accountId, amount, authToken);
            auditLog.add("SUCCESS:" + result);
            return result;
        }
    }
}

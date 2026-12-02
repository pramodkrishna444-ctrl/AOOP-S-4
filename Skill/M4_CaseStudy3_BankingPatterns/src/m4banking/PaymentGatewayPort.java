package m4banking;

/**
 * Domain Port protected by the Adapter pattern from external gateway vocabulary churn.
 */
public interface PaymentGatewayPort {
    record GatewayReceipt(String gatewayName, String referenceId, boolean accepted) {}
    GatewayReceipt charge(String accountId, double amount);
}

package m4banking;

import java.util.ArrayList;
import java.util.List;

/**
 * Verifies Adapter, Decorator ordering, Protection Proxy, Composite, Flyweight, Bridge,
 * and the explicit TransactionLifecycle state machine.
 */
public final class BankingPatternsTest {
    public static void main(String[] args) {
        // 1. Adapters:
        PaymentGatewayPort xmlGw = new LegacyXmlGatewayAdapter(new LegacyXmlGatewayAdapter.LegacyXmlGateway());
        PaymentGatewayPort restGw = new ModernRestGatewayAdapter(new ModernRestGatewayAdapter.ModernRestGateway());
        if (!xmlGw.charge("A1", 250).accepted() || !restGw.charge("A1", 250).accepted()) {
            throw new AssertionError("Adapters failed.");
        }

        // 2. Decorator + Proxy order impact:
        // Security -> Retry -> AuditLogging -> Core: unauthorized request fails BEFORE retry or core logging!
        List<String> logs = new ArrayList<>();
        TransactionHandler stack = new TransactionHandler.SecurityProtectionProxy(
                new TransactionHandler.RetryDecorator(
                        new TransactionHandler.AuditLoggingDecorator(
                                new TransactionHandler.CoreGatewayHandler(restGw), logs),
                        2));

        String res = stack.handle("FLAKY", 500.0, "VALID-TOKEN");
        if (!res.startsWith("ModernREST:") || logs.size() != 3) {
            // Attempt 1 logs ATTEMPT then throws; Attempt 2 logs ATTEMPT + SUCCESS -> 3 entries.
            throw new AssertionError("Expected retry + inner audit logging = 3 log entries, got " + logs.size());
        }

        boolean blocked = false;
        try {
            stack.handle("FLAKY", 500.0, "BAD-TOKEN");
        } catch (SecurityException expected) {
            blocked = true;
        }
        if (!blocked || logs.size() != 3) {
            throw new AssertionError("Outer SecurityProtectionProxy should block before inner retry/logging.");
        }

        // 3. Composite + Flyweight:
        AccountHierarchy.PlanFlyweightFactory flyFactory = new AccountHierarchy.PlanFlyweightFactory();
        var gold1 = new AccountHierarchy.IndividualAccount("A1", 10000, flyFactory.getPlan("GOLD"));
        var gold2 = new AccountHierarchy.IndividualAccount("A2", 15000, flyFactory.getPlan("GOLD"));
        if (gold1.getPlan() != gold2.getPlan() || flyFactory.cachedPlanCount() != 1) {
            throw new AssertionError("Flyweight sharing failed.");
        }
        var portfolio = new AccountHierarchy.AccountPortfolioGroup("Family");
        portfolio.add(gold1);
        portfolio.add(gold2);
        if (Math.abs(portfolio.totalBalance() - 25000.0) > 1e-6) {
            throw new AssertionError("Composite sum failed.");
        }

        // 4. Bridge:
        var alert = new NotificationBridge.UrgentFraudAlert(new NotificationBridge.SmsChannel());
        if (!alert.send("Card #9912").contains("[SMS] URGENT FRAUD ALERT")) {
            throw new AssertionError("Bridge alert failed.");
        }

        // 5. State machine:
        TransactionLifecycle life = new TransactionLifecycle();
        life.authorize();
        life.settle();
        life.reverse();
        boolean invalidTransition = false;
        try {
            life.settle();
        } catch (IllegalStateException expected) {
            invalidTransition = true;
        }
        if (!invalidTransition) {
            throw new AssertionError("Expected invalid transition after REVERSED.");
        }

        System.out.println("[PASS] M4 Case Study 3: All structural, behavioural, and state-machine tests passed!");
    }
}

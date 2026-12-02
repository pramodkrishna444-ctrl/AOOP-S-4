package hospital;

import java.util.Objects;

/**
 * SRP + OCP + DIP: Generates invoices using an injected {@link BillingStrategy}
 * and publishes billing events without hard-coding payment rules or notification channels.
 */
public final class BillingService {
    private final HospitalEventBus eventBus;

    public BillingService(HospitalEventBus eventBus) {
        this.eventBus = Objects.requireNonNull(eventBus);
    }

    public double generateInvoice(Patient patient, double baseCharges, BillingStrategy strategy) {
        Objects.requireNonNull(patient, "patient must not be null.");
        Objects.requireNonNull(strategy, "strategy must not be null.");
        double payable = strategy.computePayableAmount(baseCharges);
        eventBus.publish("INVOICE_GENERATED",
                patient.getPatientId() + " | plan=" + strategy.getPlanName() + " | payable=" + payable);
        return payable;
    }
}

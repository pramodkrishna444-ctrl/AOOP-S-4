package hospital;

import java.util.ArrayList;
import java.util.List;

/**
 * Verifies SRP, OCP, LSP, ISP, DIP, Strategy, Factory, and Observer patterns
 * in the redesigned Hospital Management System, including low-cost addition of a new service.
 */
public final class HospitalSystemTest {

    /** New service added WITHOUT modifying any existing hospital class (OCP + LSP). */
    private static final class TelemedicineConsultService implements DiagnosticService {
        @Override public String getServiceCode() { return "TELE-CARDIO"; }
        @Override public double getFee() { return 800.0; }

        @Override
        public DiagnosticReport perform(Patient patient) {
            return new DiagnosticReport(getServiceCode(), patient.getPatientId(),
                    "Remote cardiology tele-consultation completed", getFee());
        }
    }

    public static void main(String[] args) {
        // 1. Setup DIP + Observer event bus:
        HospitalEventBus eventBus = new HospitalEventBus();
        List<String> auditEvents = new ArrayList<>();
        List<String> externalFhirEvents = new ArrayList<>();
        eventBus.subscribe((type, payload) -> auditEvents.add(type + ":" + payload));
        eventBus.subscribe((type, payload) -> externalFhirEvents.add("FHIR_SYNC[" + type + "]"));

        // 2. Patient Registration (SRP + DIP):
        PatientRegistrationService registration = new PatientRegistrationService(
                new PatientValidator(), new InMemoryPatientRepository(), eventBus);
        Patient p = new Patient("P-1001", "M. Pramod", 20, "9876543210");
        registration.register(p);
        assertTrue(auditEvents.size() == 1 && externalFhirEvents.size() == 1,
                "Observers were not notified on registration.");

        // 3. Factory + LSP/ISP Diagnostics + Low-cost extension:
        DiagnosticServiceFactory factory = new DiagnosticServiceFactory();
        factory.register("LAB-CBC", BloodPanelService::new);
        factory.register("RAD-MRI", MriScanService::new);
        factory.register("TELE-CARDIO", TelemedicineConsultService::new); // Added at runtime with 0 edits!

        double totalCharges = 0;
        for (String code : List.of("LAB-CBC", "RAD-MRI", "TELE-CARDIO")) {
            DiagnosticService service = factory.create(code);
            DiagnosticReport report = service.perform(p);
            assertTrue(report != null && !report.findings().isBlank(), "LSP DiagnosticReport contract failed.");
            totalCharges += report.fee();
        }
        assertTrue(Math.abs(totalCharges - 5950.0) < 1e-6, "Unexpected diagnostic fee sum: " + totalCharges);

        // 4. OCP + Strategy Billing:
        BillingService billing = new BillingService(eventBus);
        double selfPay = billing.generateInvoice(p, totalCharges, new SelfPayBillingStrategy());
        double insured = billing.generateInvoice(p, totalCharges, new InsuranceBillingStrategy(0.80));
        double seniorDiscount = billing.generateInvoice(p, totalCharges, new BillingStrategy() {
            @Override public String getPlanName() { return "SENIOR_30"; }
            @Override public double computePayableAmount(double base) { return base * 0.70; }
        });
        assertTrue(Math.abs(selfPay - 5950.0) < 1e-6, "SelfPay failed");
        assertTrue(Math.abs(insured - 1190.0) < 1e-6, "Insurance 80% failed");
        assertTrue(Math.abs(seniorDiscount - 4165.0) < 1e-6, "Senior strategy extension failed");
        assertTrue(auditEvents.size() == 4, "Expected 1 registration + 3 invoice events.");

        System.out.println("[PASS] All Case Study 5 SOLID & Design Pattern verification tests passed!");
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError(msg);
        }
    }
}

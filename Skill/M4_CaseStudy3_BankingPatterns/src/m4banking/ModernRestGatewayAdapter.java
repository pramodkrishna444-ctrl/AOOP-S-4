package m4banking;

/**
 * Incompatible external gateway 2 (modern JSON/paise REST API) and its Adapter.
 */
public final class ModernRestGatewayAdapter implements PaymentGatewayPort {

    public static final class ModernRestGateway {
        public String chargeCents(String accountToken, long minorUnits) {
            return minorUnits > 0 ? "REST_OK:" + accountToken : "REST_DECLINED";
        }
    }

    private final ModernRestGateway adaptee;

    public ModernRestGatewayAdapter(ModernRestGateway adaptee) {
        this.adaptee = adaptee;
    }

    @Override
    public GatewayReceipt charge(String accountId, double amount) {
        long paise = Math.round(amount * 100);
        String resp = adaptee.chargeCents(accountId, paise);
        boolean ok = resp.startsWith("REST_OK:");
        return new GatewayReceipt("ModernREST", ok ? resp : "NONE", ok);
    }
}

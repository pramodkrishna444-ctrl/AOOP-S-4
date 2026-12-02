package m4banking;

/**
 * Incompatible external gateway 1 (legacy XML wire API) and its Adapter.
 */
public final class LegacyXmlGatewayAdapter implements PaymentGatewayPort {

    public static final class LegacyXmlGateway {
        public String executeWire(String xmlPayload) {
            if (!xmlPayload.contains("<amount>") || xmlPayload.contains("<amount>0.0")) {
                return "<wire><status>ERR</status></wire>";
            }
            return "<wire><status>OK</status><ref>XML-9001</ref></wire>";
        }
    }

    private final LegacyXmlGateway adaptee;

    public LegacyXmlGatewayAdapter(LegacyXmlGateway adaptee) {
        this.adaptee = adaptee;
    }

    @Override
    public GatewayReceipt charge(String accountId, double amount) {
        String xml = "<wire><acct>" + accountId + "</acct><amount>" + amount + "</amount></wire>";
        String response = adaptee.executeWire(xml);
        boolean ok = response.contains("<status>OK</status>");
        return new GatewayReceipt("LegacyXML", ok ? "XML-9001" : "NONE", ok);
    }
}

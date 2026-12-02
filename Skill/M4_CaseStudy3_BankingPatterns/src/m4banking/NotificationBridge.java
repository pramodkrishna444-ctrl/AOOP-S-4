package m4banking;

/**
 * Bridge Pattern separating Alert abstraction (Urgent vs Summary) from DeliveryChannel implementation (SMS vs Email).
 */
public final class NotificationBridge {
    public interface DeliveryChannel {
        String deliver(String formattedAlert);
    }

    public static final class SmsChannel implements DeliveryChannel {
        @Override public String deliver(String msg) { return "[SMS] " + msg; }
    }

    public static final class EmailChannel implements DeliveryChannel {
        @Override public String deliver(String msg) { return "[EMAIL] " + msg; }
    }

    public static abstract class BankAlert {
        protected final DeliveryChannel channel;

        protected BankAlert(DeliveryChannel channel) {
            this.channel = channel;
        }

        public abstract String send(String detail);
    }

    public static final class UrgentFraudAlert extends BankAlert {
        public UrgentFraudAlert(DeliveryChannel channel) { super(channel); }

        @Override
        public String send(String detail) {
            return channel.deliver("URGENT FRAUD ALERT: " + detail);
        }
    }
}

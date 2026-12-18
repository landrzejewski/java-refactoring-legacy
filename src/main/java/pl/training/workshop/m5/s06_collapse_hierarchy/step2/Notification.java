package pl.training.workshop.m5.s06_collapse_hierarchy.step2;

import pl.training.workshop.m5.s06_collapse_hierarchy.Channel;
import pl.training.workshop.m5.s06_collapse_hierarchy.NotificationView;

/** Powiadomienie dla klienta: adresat, treść i kanał. */
public class Notification implements NotificationView {
    private final String to;
    private final String body;
    private final Channel channel;

    protected Notification(String to, String body, Channel channel) {
        this.to = to;
        this.body = body;
        this.channel = channel;
    }

    /** Metoda fabrykująca: klienci przestają zależeć od konstruktora podklasy (krok 1). */
    public static Notification email(String to, String body) {
        return new EmailNotification(to, body);
    }

    public static Notification sms(String phone, String body) {
        return new SmsNotification(phone, body);
    }

    @Override
    public String to() {
        return to;
    }

    @Override
    public String body() {
        return body;
    }

    @Override
    public Channel channel() {
        return channel;
    }
}

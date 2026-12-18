package pl.training.workshop.m5.s06_collapse_hierarchy.step4;

import pl.training.workshop.m5.s06_collapse_hierarchy.Channel;
import pl.training.workshop.m5.s06_collapse_hierarchy.NotificationView;

/**
 * Krok 4: hierarchia spłaszczona. Jedyna rzeczywista różnica między dawnymi podklasami - kanał - jest
 * zapisana w metodach fabrykujących. Klasa jest {@code final}, a konstruktor prywatny.
 */
public final class Notification implements NotificationView {
    private final String to;
    private final String body;
    private final Channel channel;

    private Notification(String to, String body, Channel channel) {
        this.to = to;
        this.body = body;
        this.channel = channel;
    }

    public static Notification email(String to, String body) {
        return new Notification(to, body, Channel.EMAIL);
    }

    public static Notification sms(String phone, String body) {
        return new Notification(phone, body, Channel.SMS);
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

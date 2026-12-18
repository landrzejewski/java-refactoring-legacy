package pl.training.workshop.m5.s06_collapse_hierarchy.start;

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

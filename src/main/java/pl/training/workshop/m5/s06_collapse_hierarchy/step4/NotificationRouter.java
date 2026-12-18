package pl.training.workshop.m5.s06_collapse_hierarchy.step4;

import pl.training.workshop.m5.s06_collapse_hierarchy.Channel;
import pl.training.workshop.m5.s06_collapse_hierarchy.Outbox;

/** Wybiera bramkę według typu powiadomienia. */
class NotificationRouter {
    private final Outbox outbox;

    NotificationRouter(Outbox outbox) {
        this.outbox = outbox;
    }

    void route(Notification notification, String text) {
        if (notification.channel() == Channel.EMAIL) {
            outbox.email(notification.to(), text);
        } else {
            outbox.sms(notification.to(), text);
        }
    }
}

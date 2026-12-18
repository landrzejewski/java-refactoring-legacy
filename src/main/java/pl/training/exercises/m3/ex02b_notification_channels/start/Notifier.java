package pl.training.exercises.m3.ex02b_notification_channels.start;

import pl.training.exercises.m3.ex02b_notification_channels.Notifications;
import pl.training.exercises.m3.ex02b_notification_channels.Outbox;

/** Start: wiedza o kanałach w trzech instrukcjach switch. */
public final class Notifier implements Notifications {
    private final Outbox outbox;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Notifier(Outbox outbox) {
        this.outbox = outbox;
    }

    @Override
    public int maxLength(String channel) {
        switch (channel) {
            case "email":
                return 2000;
            case "sms":
                return 160;
            default:
                throw new IllegalArgumentException("unknown channel: " + channel);
        }
    }

    @Override
    public String format(String channel, String message) {
        switch (channel) {
            case "email":
                return "Sklep ShopLegacy\n\n" + message;
            case "sms":
                return "SHOP: " + message;
            default:
                throw new IllegalArgumentException("unknown channel: " + channel);
        }
    }

    @Override
    public void send(String channel, String recipient, String message) {
        switch (channel) {
            case "email":
            case "sms":
                if (message.length() > maxLength(channel)) {
                    throw new IllegalArgumentException("message too long for " + channel + ": "
                            + message.length() + " > " + maxLength(channel));
                }
                outbox.deliver(channel, recipient, format(channel, message));
                break;
            default:
                throw new IllegalArgumentException("unknown channel: " + channel);
        }
    }
}

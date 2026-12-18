package pl.training.exercises.m3.ex02b_notification_channels.solution;

import java.util.Map;

import pl.training.exercises.m3.ex02b_notification_channels.Notifications;
import pl.training.exercises.m3.ex02b_notification_channels.Outbox;

/** Rozwiązanie: kanały to obiekty; nazwa zamienia się w kanał w jednym miejscu. */
public final class Notifier implements Notifications {
    private final Map<String, NotificationChannel> channels = Map.of(
            "email", new EmailChannel(),
            "sms", new SmsChannel(),
            "push", new PushChannel());
    private final Outbox outbox;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Notifier(Outbox outbox) {
        this.outbox = outbox;
    }

    @Override
    public int maxLength(String channel) {
        return channel(channel).maxLength();
    }

    @Override
    public String format(String channel, String message) {
        return channel(channel).format(message);
    }

    @Override
    public void send(String channel, String recipient, String message) {
        NotificationChannel target = channel(channel);
        if (message.length() > target.maxLength()) {
            throw new IllegalArgumentException("message too long for " + channel + ": "
                    + message.length() + " > " + target.maxLength());
        }
        outbox.deliver(channel, recipient, target.format(message));
    }

    private NotificationChannel channel(String name) {
        NotificationChannel channel = channels.get(name);
        if (channel == null) {
            throw new IllegalArgumentException("unknown channel: " + name);
        }
        return channel;
    }
}

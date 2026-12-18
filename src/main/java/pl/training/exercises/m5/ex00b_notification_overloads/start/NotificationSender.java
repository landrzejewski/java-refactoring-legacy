package pl.training.exercises.m5.ex00b_notification_overloads.start;

import pl.training.exercises.m5.ex00b_notification_overloads.MessageGateway;

/** Wysyła powiadomienia. Dwa PRZECIĄŻENIA o spokrewnionych typach - wersję wybiera kompilator. */
public class NotificationSender {
    private final MessageGateway gateway;

    public NotificationSender(MessageGateway gateway) {
        this.gateway = gateway;
    }

    public void send(Notification notification) {
        gateway.deliver("email", notification.recipient(), notification.text());
    }

    public void send(SmsNotification notification) {
        String text = "[Sklep] " + notification.text();
        if (text.length() > 160) {
            text = text.substring(0, 157) + "...";
        }
        gateway.deliver("sms", notification.recipient(), text);
    }
}

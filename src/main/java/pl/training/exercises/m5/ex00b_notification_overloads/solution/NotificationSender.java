package pl.training.exercises.m5.ex00b_notification_overloads.solution;

import pl.training.exercises.m5.ex00b_notification_overloads.MessageGateway;

/** Wysyła powiadomienia. Jedna metoda zamiast przeciążeń: różnice wyrażają nadpisane metody powiadomienia. */
public class NotificationSender {
    private final MessageGateway gateway;

    public NotificationSender(MessageGateway gateway) {
        this.gateway = gateway;
    }

    public void send(Notification notification) {
        gateway.deliver(notification.channel(), notification.recipient(), notification.outgoingText());
    }
}

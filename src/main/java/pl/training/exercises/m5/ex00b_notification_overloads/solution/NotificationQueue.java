package pl.training.exercises.m5.ex00b_notification_overloads.solution;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m5.ex00b_notification_overloads.MessageGateway;
import pl.training.exercises.m5.ex00b_notification_overloads.NotificationInfo;
import pl.training.exercises.m5.ex00b_notification_overloads.QueueOperations;

/**
 * Kolejka: jedna lista {@code List<Notification>}, bezpieczna, bo {@code send} nie ma już przeciążeń.
 * Wysyłka idzie w kolejności dodania (w start: najpierw e-maile, potem SMS-y) - kontrakt kolejki tej kolejności
 * nie obiecuje, ale przed taką zmianą trzeba sprawdzić, czy ktoś na niej polega.
 */
public class NotificationQueue implements QueueOperations {
    private final List<Notification> pending = new ArrayList<>();
    private final List<Notification> history = new ArrayList<>();
    private final NotificationSender sender;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public NotificationQueue(MessageGateway gateway) {
        this.sender = new NotificationSender(gateway);
    }

    @Override
    public NotificationInfo queueEmail(String id, String address, String text) {
        return queue(new Notification(id, address, text));
    }

    @Override
    public NotificationInfo queueSms(String id, String phone, String text) {
        return queue(new SmsNotification(id, phone, text));
    }

    @Override
    public int flush() {
        for (Notification notification : pending) {
            sender.send(notification);
            history.add(notification);
        }
        int count = pending.size();
        pending.clear();
        return count;
    }

    @Override
    public void resend(String id) {
        for (Notification notification : history) {
            if (notification.id().equals(id)) {
                sender.send(notification);
                return;
            }
        }
        throw new IllegalArgumentException("no sent notification " + id);
    }

    private Notification queue(Notification notification) {
        pending.add(notification);
        return notification;
    }
}

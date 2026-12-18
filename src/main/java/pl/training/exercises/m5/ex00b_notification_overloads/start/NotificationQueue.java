package pl.training.exercises.m5.ex00b_notification_overloads.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m5.ex00b_notification_overloads.MessageGateway;
import pl.training.exercises.m5.ex00b_notification_overloads.NotificationInfo;
import pl.training.exercises.m5.ex00b_notification_overloads.QueueOperations;

/** Kolejka: osobne listy e-maili i SMS-ów, żeby kompilator wybrał właściwe {@code send(...)}. */
public class NotificationQueue implements QueueOperations {
    private final List<Notification> emails = new ArrayList<>();
    private final List<SmsNotification> sms = new ArrayList<>();
    private final List<Notification> history = new ArrayList<>();
    private final NotificationSender sender;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public NotificationQueue(MessageGateway gateway) {
        this.sender = new NotificationSender(gateway);
    }

    @Override
    public NotificationInfo queueEmail(String id, String address, String text) {
        Notification notification = new Notification(id, address, text);
        emails.add(notification);
        return notification;
    }

    @Override
    public NotificationInfo queueSms(String id, String phone, String text) {
        SmsNotification notification = new SmsNotification(id, phone, text);
        sms.add(notification);
        return notification;
    }

    @Override
    public int flush() {
        int count = 0;
        for (Notification notification : emails) {
            sender.send(notification);
            history.add(notification);
            count++;
        }
        for (SmsNotification notification : sms) {
            sender.send(notification);
            history.add(notification);
            count++;
        }
        emails.clear();
        sms.clear();
        return count;
    }

    @Override
    public void resend(String id) {
        for (Notification notification : history) {
            if (notification.id().equals(id)) {
                if (notification instanceof SmsNotification text) {
                    sender.send(text);
                } else {
                    sender.send(notification);
                }
                return;
            }
        }
        throw new IllegalArgumentException("no sent notification " + id);
    }
}

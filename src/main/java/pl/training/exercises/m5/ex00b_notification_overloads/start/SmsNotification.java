package pl.training.exercises.m5.ex00b_notification_overloads.start;

/** Powiadomienie SMS: odbiorca to numer telefonu. */
public class SmsNotification extends Notification {
    public SmsNotification(String id, String phone, String text) {
        super(id, phone, text);
    }
}

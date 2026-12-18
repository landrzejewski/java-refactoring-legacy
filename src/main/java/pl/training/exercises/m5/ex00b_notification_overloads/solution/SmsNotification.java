package pl.training.exercises.m5.ex00b_notification_overloads.solution;

/** Powiadomienie SMS: odbiorca to numer telefonu, treść z prefiksem i skrócona do 160 znaków. */
public class SmsNotification extends Notification {
    public SmsNotification(String id, String phone, String text) {
        super(id, phone, text);
    }

    @Override
    public String channel() {
        return "sms";
    }

    @Override
    public String outgoingText() {
        String text = "[Sklep] " + text();
        if (text.length() > 160) {
            text = text.substring(0, 157) + "...";
        }
        return text;
    }
}

package pl.training.exercises.m5.ex00b_notification_overloads.start;

import pl.training.exercises.m5.ex00b_notification_overloads.NotificationInfo;

/** Powiadomienie. Obiekt tej klasy (bez podklasy) to e-mail. */
public class Notification implements NotificationInfo {
    private final String id;
    private final String recipient;
    private final String text;

    public Notification(String id, String recipient, String text) {
        this.id = id;
        this.recipient = recipient;
        this.text = text;
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public String recipient() {
        return recipient;
    }

    @Override
    public String text() {
        return text;
    }
}

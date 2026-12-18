package pl.training.exercises.m5.ex00b_notification_overloads.solution;

import pl.training.exercises.m5.ex00b_notification_overloads.NotificationInfo;

/**
 * Powiadomienie. Obiekt tej klasy (bez podklasy) to e-mail. Kanał i treść do wysłania to metody NADPISYWANE:
 * wybiera je maszyna wirtualna według klasy obiektu, a nie kompilator według typu zmiennej.
 */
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

    public String channel() {
        return "email";
    }

    public String outgoingText() {
        return text;
    }
}

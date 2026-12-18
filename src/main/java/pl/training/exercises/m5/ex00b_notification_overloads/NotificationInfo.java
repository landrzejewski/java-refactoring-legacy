package pl.training.exercises.m5.ex00b_notification_overloads;

/** Kontrakt ćwiczenia: powiadomienie widziane przez testy. Implementuje go klasa bazowa {@code Notification}. */
public interface NotificationInfo {
    String id();

    String recipient();

    String text();
}

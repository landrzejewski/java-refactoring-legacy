package pl.training.exercises.m5.ex00b_notification_overloads;

/**
 * Kontrakt ćwiczenia: kolejka powiadomień do wysłania. Implementuje go klasa {@code NotificationQueue}
 * (konstruktor {@code NotificationQueue(MessageGateway)} - nie zmieniaj sygnatury).
 */
public interface QueueOperations {
    NotificationInfo queueEmail(String id, String address, String text);

    NotificationInfo queueSms(String id, String phone, String text);

    /** Wysyła wszystkie zakolejkowane powiadomienia, opróżnia kolejkę i zwraca liczbę wysłanych. */
    int flush();

    /** Ponownie wysyła powiadomienie o danym identyfikatorze (także już wysłane). */
    void resend(String id);
}

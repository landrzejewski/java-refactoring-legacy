package pl.training.exercises.m1.ex06_notification_patches;

/** Kontrakt ćwiczenia: treść SMS-a i powiadomienia push o zmianie statusu zamówienia. Nie zmieniaj go. */
public interface Notifications {
    String sms(String orderId, String status, boolean english);

    String push(String orderId, String status, boolean english);
}

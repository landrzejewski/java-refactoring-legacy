package pl.training.exercises.m6.ex17_single_channel;

/** Kontrakt ćwiczenia: powiadomienia o zamówieniu. Nie zmieniaj. */
public interface OrderNotifications {
    void orderConfirmed(String email, String phone, String orderId);

    void orderShipped(String email, String phone, String orderId);

    void orderCancelled(String email, String phone, String orderId);
}

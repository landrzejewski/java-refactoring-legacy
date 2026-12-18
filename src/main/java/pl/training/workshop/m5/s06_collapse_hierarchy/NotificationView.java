package pl.training.workshop.m5.s06_collapse_hierarchy;

/** Kontrakt sceny: powiadomienie widziane przez testy. Implementuje go klasa {@code Notification}. Nie zmieniaj go. */
public interface NotificationView {
    String to();

    String body();

    Channel channel();
}

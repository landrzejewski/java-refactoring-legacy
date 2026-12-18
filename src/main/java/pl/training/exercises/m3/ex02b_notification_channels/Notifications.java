package pl.training.exercises.m3.ex02b_notification_channels;

/**
 * Kontrakt ćwiczenia: powiadomienia klienta różnymi kanałami. Nie zmieniaj.
 *
 * <ul>
 *   <li>{@code email}: limit 2000 znaków, treść {@code "Sklep ShopLegacy\n\n<wiadomość>"}.</li>
 *   <li>{@code sms}: limit 160 znaków, treść {@code "SHOP: <wiadomość>"}.</li>
 * </ul>
 * Nieznany kanał: {@code IllegalArgumentException("unknown channel: <kanał>")} w każdej operacji.
 */
public interface Notifications {
    int maxLength(String channel);

    String format(String channel, String message);

    /** @throws IllegalArgumentException {@code "message too long for <kanał>: <długość> > <limit>"} */
    void send(String channel, String recipient, String message);
}

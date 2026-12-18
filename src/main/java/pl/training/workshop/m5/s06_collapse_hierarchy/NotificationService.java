package pl.training.workshop.m5.s06_collapse_hierarchy;

import java.util.Map;

/**
 * Kontrakt sceny: moduł powiadomień, czyli wszyscy klienci hierarchii {@code Notification}. Implementuje go klasa
 * {@code NotificationCenter} każdego wariantu (konstruktor {@code NotificationCenter(Outbox, Properties)} - nie
 * zmieniaj sygnatury). Nie zmieniaj tego interfejsu.
 *
 * <p>Wiersz zapisu to mapa kolumn {@code type}, {@code to}, {@code body} - tak wygląda tabela powiadomień w bazie.
 */
public interface NotificationService {
    NotificationView email(String to, String body);

    NotificationView sms(String phone, String body);

    /** Wysyła powiadomienie właściwą bramką, w treści według szablonu kanału. */
    void send(NotificationView notification);

    /** Wiersz do zapisania w tabeli powiadomień. */
    Map<String, String> save(NotificationView notification);

    /** Odczyt wiersza zapisanego wcześniej - także przez starsze wersje systemu. */
    NotificationView load(Map<String, String> row);
}

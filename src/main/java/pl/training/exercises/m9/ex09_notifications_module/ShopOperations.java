package pl.training.exercises.m9.ex09_notifications_module;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontrakt ćwiczenia: API sklepu i punkty obserwacji dla golden master. Testy rozmawiają z wariantem tylko
 * przez ten interfejs oraz przez {@code new ShopApp()} i {@code ShopApp.resetAll()} - nie zmieniaj ich.
 */
public interface ShopOperations {
    void registerCustomer(String id, String name, String email, String phone);

    void changePhone(String customerId, String phone);

    /** Zwraca numer zamówienia albo komunikat błędu zaczynający się od "ERR". */
    String placeOrder(String customerId, BigDecimal total, boolean express);

    String pay(String orderId);

    String ship(String orderId);

    /** Historia powiadomień klienta - z tej operacji korzysta infolinia. */
    List<String> notificationHistory(String customerId);

    /** Obserwacja: wszystko, co wyszło na zewnątrz (e-mail i SMS), w kolejności. */
    List<String> outbox();
}

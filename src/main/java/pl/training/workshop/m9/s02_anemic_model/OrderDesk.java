package pl.training.workshop.m9.s02_anemic_model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontrakt sceny: wszystkie wejścia, którymi sklep zmienia zamówienie (koszyk, panel administracyjny, import
 * z pliku partnera, płatność, anulowanie). Implementuje go {@code OrderDeskApp} w pakiecie wariantu -
 * nie zmieniaj interfejsu ani bezparametrowego konstruktora {@code OrderDeskApp()}.
 */
public interface OrderDesk {
    /** Zakłada otwarte zamówienie i zwraca jego numer, np. {@code O-1}. */
    String open(String customerId);

    void addAtCheckout(String orderId, String sku, int quantity, BigDecimal unitPrice);

    void addInAdminPanel(String orderId, String sku, int quantity, BigDecimal unitPrice);

    void addFromImport(String orderId, String sku, int quantity, BigDecimal unitPrice);

    /** Zapytanie: czy zamówienie można złożyć. Nie ma skutków ubocznych. */
    boolean canSubmit(String orderId);

    /** Polecenie: składa zamówienie (zapisuje je w repozytorium) albo zgłasza wyjątek. */
    void submit(String orderId);

    int submittedCount();

    void pay(String orderId);

    void cancel(String orderId);

    OrderStatus status(String orderId);

    BigDecimal total(String orderId);

    int lineCount(String orderId);

    /** To, co zwraca {@code Order.getLines()}: test sprawdza, czy przez kolekcję da się ominąć reguły. */
    List<?> exposedLines(String orderId);
}

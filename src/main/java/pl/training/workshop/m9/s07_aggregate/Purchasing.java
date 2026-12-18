package pl.training.workshop.m9.s07_aggregate;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontrakt sceny: trzy ścieżki wejścia, którymi pozycje trafiają do zamówienia zakupowego klienta firmowego (B2B),
 * oraz odczyty potrzebne testom. Nie zmieniaj go - refaktoryzacja dzieje się w pakietach wariantów.
 *
 * <p>Niezmienniki zamówienia (slajd 9.7, „Niezmienniki i granica spójności”): najwyżej 20 pozycji, wartość nie
 * przekracza zatwierdzonego limitu, opłaconego zamówienia nie można zmieniać.
 */
public interface Purchasing {
    /** Zakłada otwarte zamówienie z limitem wartości zatwierdzonym przez dział zakupów klienta. */
    void openOrder(String orderId, BigDecimal approvedLimit);

    /** Klient dodaje pozycję w sklepie ({@code CheckoutService}). */
    void addAtCheckout(String orderId, String sku, int quantity);

    /**
     * Nocny import pliku zamówień ({@code ImportService}): wiersze {@code "SKU;ilość"} w jednej transakcji.
     * Odrzucony wiersz nie przerywa importu - trafia na zwróconą listę jako {@code "wiersz -> komunikat błędu"}.
     */
    List<String> importFile(String orderId, List<String> rows);

    /** Opiekun klienta dodaje pozycję w panelu administracyjnym ({@code AdminPanel}). */
    void addInAdminPanel(String orderId, String sku, int quantity);

    void markPaid(String orderId);

    OrderSnapshot order(String orderId);

    int stock(String sku);
}

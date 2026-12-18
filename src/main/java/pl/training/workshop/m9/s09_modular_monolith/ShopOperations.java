package pl.training.workshop.m9.s09_modular_monolith;

import java.util.List;

/**
 * Kontrakt sceny: publiczne API starego sklepu (to samo co w {@code legacy/ShopManager}) i punkty obserwacji
 * dla testu golden master. Testy rozmawiają z każdym wariantem (start, step1...) wyłącznie przez ten interfejs
 * i przez konstruktor {@code ShopManager(Clock)} oraz {@code ShopManager.resetAll()} - nie zmieniaj ich.
 */
public interface ShopOperations {
    void addProduct(String sku, String name, double price, int category, int stock);

    void registerCustomer(String id, String name, String email, String phone, int type, int ordersCount);

    /** Zwraca numer zamówienia albo komunikat błędu zaczynający się od "ERR". */
    String placeOrder(String customerId, String[] skus, int[] qty, boolean express, boolean gift);

    String pay(String orderId, String card);

    String ship(String orderId);

    String cancel(String orderId, String card);

    double returnItem(String orderId, String sku, int qty, int daysSinceDelivery, String card);

    String issueInvoice(String orderId);

    String dailyReport();

    /** Saldo punktów lojalnościowych klienta. */
    int points(String customerId);

    // --- punkty obserwacji dla golden master: odczyt tego, co system zrobił na zewnątrz ---

    /** Wysłana poczta i SMS-y, w kolejności. */
    List<String> mailbox();

    /** Dziennik bramki płatności, w kolejności. */
    List<String> gatewayLog();

    /** Dziennik audytu. */
    List<String> audit();

    /** Wiersze tabeli produktów. */
    List<String> products();

    /** Wiersze tabeli faktur. */
    List<String> invoices();
}

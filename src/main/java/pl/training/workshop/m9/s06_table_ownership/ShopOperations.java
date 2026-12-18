package pl.training.workshop.m9.s06_table_ownership;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: operacje sklepu, przez które testy rozmawiają z każdym wariantem (start, step1...).
 * Punkt wejścia wariantu to {@code ShopApp} z konstruktorem bezparametrowym - nie zmieniaj go.
 */
public interface ShopOperations {
    /** Składa zamówienie i zwraca jego numer ({@code O-1}, {@code O-2}...). */
    String placeOrder(String customerId, BigDecimal total);

    /** Opłata kartą: zamówienie opłacone, klient dostaje 1 punkt za każde pełne 10 zł. */
    void payByCard(String orderId);

    /** Opłata punktami: 1 punkt = 0,10 zł, koszt w punktach zaokrąglany w górę. Za taką płatność nie ma punktów. */
    void payWithPoints(String orderId);

    /** Punkty przyznane poza zamówieniem (np. bonus powitalny). */
    void grantPoints(String customerId, int points);

    int pointsOf(String customerId);

    /** Raport sprzedaży: zamówienia ze statusem i saldem punktów klienta. */
    String salesReport();
}

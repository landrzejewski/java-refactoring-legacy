package pl.training.workshop.m2.s01_observable_behavior;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: przez ten interfejs testy rozmawiają z każdym wariantem {@code PaymentService}.
 * Nie zmieniaj go - refaktoryzacja dzieje się wewnątrz pakietów start, step1...
 */
public interface Payments {
    /** Obciąża kartę kwotą brutto zamówienia, wysyła potwierdzenie i oznacza zamówienie jako opłacone. */
    BigDecimal pay(String orderId);

    /** Eksport opłaconych zamówień dla księgowości: nagłówek i po jednym wierszu na płatność. */
    String exportCsv();
}

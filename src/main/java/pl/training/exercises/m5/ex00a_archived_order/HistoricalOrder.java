package pl.training.exercises.m5.ex00a_archived_order;

import java.math.BigDecimal;

/**
 * Kontrakt ćwiczenia: zamówienie z lat ubiegłych zaimportowane do raportów sprzedaży. Nie wolno go wysyłać ani
 * zmieniać. Implementuje go klasa {@code ArchivedOrder}. Nie zmieniaj go.
 */
public interface HistoricalOrder {
    String number();

    int year();

    BigDecimal total();
}

package pl.training.workshop.m6.s16_templatemethod;

import java.time.LocalTime;

import pl.training.workshop.shared.Money;

/**
 * Stabilny kontrakt sceny: sprzedaż na jeden seans dnia (godzina, tytuł, liczba biletów, kwota).
 *
 * <p>Rekord leży poza pakietami {@code start} i {@code stepN}, bo korzystają z niego wszystkie
 * warianty i oba testy. Dzięki temu {@code warsztat.sh jump} może podmienić {@code start} na
 * dowolny krok, a test równoważności dalej się kompiluje.
 */
public record Sale(LocalTime time, String title, int tickets, Money amount) {
}

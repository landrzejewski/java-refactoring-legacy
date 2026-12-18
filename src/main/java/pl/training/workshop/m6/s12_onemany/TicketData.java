package pl.training.workshop.m6.s12_onemany;

import java.time.LocalDateTime;

import pl.training.workshop.shared.Money;

/**
 * Stabilny kontrakt sceny: zapłacona cena biletu i początek seansu.
 *
 * <p>Rekord leży poza {@code start} i {@code stepN}, więc testy i wszystkie warianty używają
 * tego samego typu danych. Sam nie zna reguły zwrotu - ta zmienia miejsce w kolejnych krokach.
 */
public record TicketData(Money price, LocalDateTime showStart) {
}

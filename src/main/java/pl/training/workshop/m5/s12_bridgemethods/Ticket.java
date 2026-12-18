package pl.training.workshop.m5.s12_bridgemethods;

import pl.training.workshop.shared.Money;

/**
 * Stabilny kontrakt sceny s12 (wspólny dla start i wszystkich kroków): bilet z ceną bazową.
 *
 * Leży poza katalogami {@code start} i {@code stepN}, więc refaktoryzacja go nie dotyka. To ważne
 * dla tej sceny: po erasure parametr typu {@code T extends Ticket} staje się właśnie {@code Ticket},
 * i taki typ parametru ma metoda bridge generowana przez kompilator.
 */
public interface Ticket {
    Money basePrice();
}

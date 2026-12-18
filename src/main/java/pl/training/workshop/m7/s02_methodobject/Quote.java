package pl.training.workshop.m7.s02_methodobject;

import pl.training.workshop.shared.Money;

/**
 * Stabilny kontrakt sceny: wycena zamówienia.
 *
 * tickets to bilety z dopłatami i rabatem grupowym, fees to opłaty rezerwacyjne,
 * total = tickets + fees, a loyaltyPoints to 1 punkt za pełne 10 zł z kwoty tickets.
 */
public record Quote(Money tickets, Money fees, Money total, int loyaltyPoints) {
}

package pl.training.workshop.m5.s13_sealed.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3 sceny s13: nowy typ biletu dziecięcego (40% zniżki).
 *
 * Dopisanie go do {@code permits} wywróciło kompilację {@code PriceCalculator}: kompilator sam wskazał
 * miejsce, które trzeba uzupełnić.
 */
public record ChildTicket(Money basePrice) implements Ticket {
}

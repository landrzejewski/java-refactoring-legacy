package pl.training.workshop.m5.s01_pullupmethod.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1 sceny s01: bez zmian.
 *
 * Ta wersja {@code label()} jest wzorcem, do którego doprowadzamy dwie pozostałe.
 */
public final class StandardTicket extends Ticket {
    public StandardTicket(String title, Money basePrice) {
        super(title, basePrice);
    }

    public Money price() {
        return basePrice();
    }

    public String label() {
        return title() + ": " + price();
    }
}

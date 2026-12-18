package pl.training.workshop.m5.s01_pullupmethod.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2 sceny s01: {@code price()} dostało {@code @Override}, bo nadpisuje teraz metodę bazy.
 *
 * Ciało {@code price()} i {@code label()} bez zmian.
 */
public final class StandardTicket extends Ticket {
    public StandardTicket(String title, Money basePrice) {
        super(title, basePrice);
    }

    @Override
    public Money price() {
        return basePrice();
    }

    public String label() {
        return title() + ": " + price();
    }
}

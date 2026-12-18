package pl.training.workshop.m5.s15_compatibility.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2 sceny s15: {@code price()} odziedziczone z {@link Ticket}, tu tylko zniżka (25%).
 */
public final class StudentTicket extends Ticket {
    public StudentTicket(String title, Money basePrice) {
        super(title, basePrice);
    }

    @Override
    protected int discountPercent() {
        return 25;
    }
}

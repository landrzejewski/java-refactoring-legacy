package pl.training.workshop.m5.s01_pullupmethod.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s01: bilet na miejsce VIP, dopłata 10.00.
 *
 * Etykieta znów ma ten sam wynik, tym razem zbudowany przez {@code StringBuilder}.
 */
public final class VipTicket extends Ticket {
    public VipTicket(String title, Money basePrice) {
        super(title, basePrice);
    }

    public Money price() {
        return basePrice().plus(Money.of("10.00"));
    }

    public String label() {
        // append(Object) też woła toString(), więc tekst jest identyczny jak w pozostałych biletach
        return new StringBuilder(title()).append(": ").append(price()).toString();
    }
}

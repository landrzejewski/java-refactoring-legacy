package pl.training.workshop.m5.s01_pullupmethod.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1 sceny s01: ujednolicenie ciała metody.
 *
 * Co się zmieniło: {@code StringBuilder} zastąpiło sklejanie operatorem {@code +}, jak w
 * {@link StandardTicket}. Wynik jest ten sam. Cena VIP nie zmieniła się.
 */
public final class VipTicket extends Ticket {
    public VipTicket(String title, Money basePrice) {
        super(title, basePrice);
    }

    public Money price() {
        return basePrice().plus(Money.of("10.00"));
    }

    public String label() {
        // zmienione w kroku 1: było new StringBuilder(title()).append(": ")...
        return title() + ": " + price();
    }
}

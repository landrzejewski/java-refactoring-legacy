package pl.training.workshop.m5.s01_pullupmethod.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s01: bilet normalny, cena równa cenie bazowej.
 *
 * Etykietę skleja operatorem {@code +}. To jedna z trzech wersji tej samej metody w hierarchii;
 * pozostałe są w {@link StudentTicket} i {@link VipTicket}.
 */
public final class StandardTicket extends Ticket {
    public StandardTicket(String title, Money basePrice) {
        super(title, basePrice);
    }

    public Money price() {
        return basePrice();
    }

    // zapach: trzecia z trzech kopii tej samej etykiety, tylko inny zapis
    public String label() {
        return title() + ": " + price();
    }
}

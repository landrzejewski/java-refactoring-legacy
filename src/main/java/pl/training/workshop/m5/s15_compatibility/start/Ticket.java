package pl.training.workshop.m5.s15_compatibility.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s15: baza biletów w bibliotece kasowej.
 *
 * Nie ma ceny: każda podklasa deklaruje własne {@code price()} z adnotacją {@code @Column("cena")}.
 * Biblioteka jest używana przez skompilowane wtyczki partnerów i przez eksporter oparty na refleksji,
 * więc każdy ruch w hierarchii trzeba ocenić osobno dla źródła, binariów i refleksji.
 */
public abstract class Ticket {
    private final String title;
    private final Money basePrice;

    protected Ticket(String title, Money basePrice) {
        this.title = title;
        this.basePrice = basePrice;
    }

    public String title() {
        return title;
    }

    public Money basePrice() {
        return basePrice;
    }
}

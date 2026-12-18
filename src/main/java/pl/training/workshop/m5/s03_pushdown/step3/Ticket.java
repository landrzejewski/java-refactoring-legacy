package pl.training.workshop.m5.s03_pushdown.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3 sceny s03 (rozwiązanie): Push Down Method i Push Down Field.
 *
 * Co się zmieniło: {@code upgradeToVip()}, {@code isVipUpgraded()} i pole {@code vipUpgraded} przeszły
 * do {@link StandardTicket}. Baza obiecuje tylko to, co prawdziwe dla wszystkich biletów: cenę oraz
 * punkty rozszerzenia {@code surcharge()} i {@code discountPercent()}.
 *
 * Koszt: w opublikowanej bibliotece to zmiana łamiąca. Stary skompilowany klient ma w bajtkodzie
 * wywołanie {@code Ticket.upgradeToVip} i dostanie {@code NoSuchMethodError}, bo JVM szuka metody
 * w nadklasach, a nie w podklasach. Zachowanie w repozytorium bez zmian.
 */
public abstract class Ticket {
    private final Money basePrice;

    protected Ticket(Money basePrice) {
        this.basePrice = basePrice;
    }

    public Money price() {
        return basePrice.minus(basePrice.percent(discountPercent())).plus(surcharge());
    }

    protected Money surcharge() {
        return Money.ZERO;
    }

    protected abstract int discountPercent();
}

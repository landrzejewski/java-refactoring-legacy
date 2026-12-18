package pl.training.workshop.m5.s03_pushdown.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s03: baza obiecuje dopłatę VIP wszystkim biletom.
 *
 * Co jest nie tak: {@code upgradeToVip()}, {@code isVipUpgraded()} i pole {@code vipUpgraded} są w bazie,
 * choć sens mają tylko dla biletu normalnego. Kontrakt bazy jest szerszy niż prawda o podklasach.
 *
 * Dlaczego to boli: {@link StudentTicket} musi odmawiać wyjątkiem, a klient przed wywołaniem sprawdza
 * {@code instanceof}. Każdy nowy bilet bez VIP będzie musiał zrobić to samo.
 *
 * Gdzie patrzeć: kto naprawdę korzysta z pola {@code vipUpgraded}? Które wywołania idą przez typ bazowy?
 */
public abstract class Ticket {
    private final Money basePrice;
    // stan, który ma sens tylko dla jednej podklasy
    private boolean vipUpgraded;

    protected Ticket(Money basePrice) {
        this.basePrice = basePrice;
    }

    public void upgradeToVip() {
        vipUpgraded = true;
    }

    public boolean isVipUpgraded() {
        return vipUpgraded;
    }

    public Money price() {
        Money price = basePrice.minus(basePrice.percent(discountPercent()));
        // baza liczy dopłatę, którą zna tylko bilet normalny
        return isVipUpgraded() ? price.plus(Money.of("10.00")) : price;
    }

    protected abstract int discountPercent();
}

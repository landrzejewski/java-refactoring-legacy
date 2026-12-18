package pl.training.workshop.m6.s17_singleton.start;

import pl.training.workshop.shared.Money;

/**
 * Start: kasa biletowa - wycena biletu z ceny bazowej formatu i dopłaty 2.00 za zakup online.
 *
 * <p>Zapach: {@code new PriceList()} w środku {@link #quote}. Każda wycena tworzy i parsuje nowy
 * cennik, choć wszystkie są takie same. Zależność od cennika jest też ukryta w treści metody,
 * więc test nie może podstawić innego cennika (np. promocyjnego).
 */
public final class TicketDesk {
    public Money quote(String format, boolean online) {
        Money price = new PriceList().basePrice(format); // nowy cennik przy każdej wycenie
        return online ? price.plus(Money.of("2.00")) : price;
    }
}

package pl.training.workshop.m6.s17_singleton.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1: klient pyta o jedyną instancję zamiast robić {@code new}.
 *
 * <p>Wycena się nie zmieniła, cennik powstaje raz. Zależność jest jednak wciąż niewidoczna w
 * sygnaturze: wywołanie statyczne nie jest szwem, więc test nie podstawi innego cennika.
 */
public final class TicketDesk {
    public Money quote(String format, boolean online) {
        Money price = PriceList.getInstance().basePrice(format); // globalny punkt dostępu
        return online ? price.plus(Money.of("2.00")) : price;
    }
}

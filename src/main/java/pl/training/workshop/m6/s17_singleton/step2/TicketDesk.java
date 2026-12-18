package pl.training.workshop.m6.s17_singleton.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2: klient używa {@code PriceList.INSTANCE} - wciąż ukryta, globalna zależność.
 *
 * <p>Ten krok poprawił implementację jednej instancji, ale nie zmienił problemu klienta:
 * {@code TicketDesk} nadal sam sięga po cennik i nie da się go przetestować z innym.
 */
public final class TicketDesk {
    public Money quote(String format, boolean online) {
        Money price = PriceList.INSTANCE.basePrice(format);
        return online ? price.plus(Money.of("2.00")) : price;
    }
}

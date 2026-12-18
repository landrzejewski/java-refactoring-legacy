package pl.training.workshop.m5.s03_pushdown.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2 sceny s03: dopłata VIP liczona w podklasie przez override {@code surcharge()}.
 *
 * Korzysta jeszcze z odziedziczonego {@code isVipUpgraded()}; w kroku 3 pole i metoda trafią tutaj.
 */
public final class StandardTicket extends Ticket {
    public StandardTicket(Money basePrice) {
        super(basePrice);
    }

    @Override
    protected int discountPercent() {
        return 0;
    }

    @Override
    protected Money surcharge() {
        return isVipUpgraded() ? Money.of("10.00") : Money.ZERO;
    }
}

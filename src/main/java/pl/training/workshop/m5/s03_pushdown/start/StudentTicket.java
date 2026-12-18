package pl.training.workshop.m5.s03_pushdown.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s03: bilet studencki, 25% zniżki.
 *
 * Odziedziczył operację, której nie może wykonać, więc ją blokuje. Taki override łamie kontrakt bazy:
 * kod, który wywoła {@code upgradeToVip()} na dowolnym {@code Ticket}, może dostać wyjątek.
 */
public final class StudentTicket extends Ticket {
    public StudentTicket(Money basePrice) {
        super(basePrice);
    }

    @Override
    public void upgradeToVip() {
        // zapach: podklasa odmawia operacji, którą obiecuje typ bazowy
        throw new UnsupportedOperationException("bilet ulgowy nie ma dopłaty VIP");
    }

    @Override
    protected int discountPercent() {
        return 25;
    }
}

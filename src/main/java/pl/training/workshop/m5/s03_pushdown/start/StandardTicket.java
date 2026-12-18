package pl.training.workshop.m5.s03_pushdown.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s03: bilet normalny, jedyny, który naprawdę korzysta z dopłaty VIP.
 *
 * Operację VIP dziedziczy z bazy, sam nic o niej nie deklaruje.
 */
public final class StandardTicket extends Ticket {
    public StandardTicket(Money basePrice) {
        super(basePrice);
    }

    @Override
    protected int discountPercent() {
        return 0;
    }
}

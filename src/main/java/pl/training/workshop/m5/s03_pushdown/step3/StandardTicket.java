package pl.training.workshop.m5.s03_pushdown.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3 sceny s03: stan i operacja VIP mieszkają tam, gdzie mają sens.
 *
 * Pole {@code vipUpgraded} i metody VIP przyszły tu z bazy. Dopłata nadal liczona w {@code surcharge()}.
 */
public final class StandardTicket extends Ticket {
    // przeniesione w kroku 3 z Ticket (Push Down Field)
    private boolean vipUpgraded;

    public StandardTicket(Money basePrice) {
        super(basePrice);
    }

    public void upgradeToVip() {
        vipUpgraded = true;
    }

    public boolean isVipUpgraded() {
        return vipUpgraded;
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

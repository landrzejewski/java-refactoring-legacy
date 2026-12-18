package pl.training.workshop.m5.s03_pushdown.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2 sceny s03: najpierw zachowanie, które korzysta z pola.
 *
 * Co się zmieniło: {@code price()} dolicza dopłatę z nowej metody {@code surcharge()} (Extract Method).
 * W bazie {@code surcharge()} zwraca zero, a {@link StandardTicket} ją nadpisuje. Baza nie czyta już
 * pola {@code vipUpgraded}.
 *
 * Co bez zmian: pole i metody VIP są jeszcze tutaj, a ceny są takie same. Gdybyśmy najpierw przenieśli
 * pole, {@code price()} w bazie przestałoby się kompilować. Następny krok: Push Down pola i metod.
 */
public abstract class Ticket {
    private final Money basePrice;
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
        return basePrice.minus(basePrice.percent(discountPercent())).plus(surcharge());
    }

    // dodane w kroku 2: punkt rozszerzenia; dopłata VIP żyje już w podklasie
    protected Money surcharge() {
        return Money.ZERO;
    }

    protected abstract int discountPercent();
}

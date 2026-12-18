package pl.training.workshop.m5.s06_extractinterface.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s06: przekąska z baru.
 *
 * Ma te same dwie operacje co {@link Ticket} (cena brutto i stawka VAT, tu 23%), ale z biletem
 * nie łączy jej żaden wspólny typ.
 */
public final class Snack {
    private final String name;
    private final Money price;

    public Snack(String name, Money price) {
        this.name = name;
        this.price = price;
    }

    public String name() {
        return name;
    }

    public Money price() {
        return price;
    }

    /** Bar (popcorn, napoje): VAT 23%. */
    public int vatPercent() {
        return 23;
    }
}

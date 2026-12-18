package pl.training.workshop.m6.s06_decorator.step4;

import java.math.BigDecimal;

/** Dekorator: pakowanie na prezent. Najbardziej wewnętrzna warstwa, bo w starym kodzie naliczana jako pierwsza. */
record GiftWrapped(Item inner) implements Item {
    private static final BigDecimal GIFT_WRAP_FEE = new BigDecimal("9.99");

    @Override
    public String sku() {
        return inner.sku();
    }

    @Override
    public BigDecimal price() {
        return inner.price().add(GIFT_WRAP_FEE);
    }

    @Override
    public String description() {
        return inner.description() + " + pakowanie";
    }

    @Override
    public boolean requiresWrapping() {
        return true;
    }
}

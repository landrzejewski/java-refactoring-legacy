package pl.training.workshop.m6.s06_decorator.step4;

import java.math.BigDecimal;

/** Dekorator: dostawa ekspresowa. Dodaje opłatę po cenie z pozostałymi dodatkami - jest warstwą zewnętrzną. */
record Express(Item inner) implements Item {
    private static final BigDecimal EXPRESS_FEE = new BigDecimal("15.00");

    @Override
    public String sku() {
        return inner.sku();
    }

    @Override
    public BigDecimal price() {
        return inner.price().add(EXPRESS_FEE);
    }

    @Override
    public String description() {
        return inner.description() + " + ekspres";
    }

    @Override
    public boolean requiresWrapping() {
        return inner.requiresWrapping();
    }
}

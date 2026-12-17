package pl.training.exercises.m6.ex03_pizzeria.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** -25% od całości, razem z dodatkami. Dlatego musi być warstwą zewnętrzną. */
record LunchDeal(Pizza inner) implements Pizza {

    private static final BigDecimal PRICE_FACTOR = new BigDecimal("0.75");

    @Override
    public BigDecimal price() {
        return inner.price().multiply(PRICE_FACTOR).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String description() {
        return inner.description() + " [lunch -25%]";
    }
}

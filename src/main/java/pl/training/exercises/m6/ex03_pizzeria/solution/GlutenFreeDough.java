package pl.training.exercises.m6.ex03_pizzeria.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** +15% ceny opakowanej pizzy. Dlatego musi być pierwszą warstwą: liczy procent od samej pizzy, bez dodatków. */
record GlutenFreeDough(Pizza inner) implements Pizza {

    private static final BigDecimal SURCHARGE_RATE = new BigDecimal("0.15");

    @Override
    public BigDecimal price() {
        BigDecimal price = inner.price();
        return price.add(price.multiply(SURCHARGE_RATE).setScale(2, RoundingMode.HALF_UP));
    }

    @Override
    public String description() {
        return inner.description() + ", ciasto bezglutenowe";
    }
}

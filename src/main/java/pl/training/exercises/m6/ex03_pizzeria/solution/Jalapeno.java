package pl.training.exercises.m6.ex03_pizzeria.solution;

import java.math.BigDecimal;

record Jalapeno(Pizza inner) implements Pizza {

    private static final BigDecimal PRICE = new BigDecimal("3.00");

    @Override
    public BigDecimal price() {
        return inner.price().add(PRICE);
    }

    @Override
    public String description() {
        return inner.description() + ", jalapeno";
    }
}

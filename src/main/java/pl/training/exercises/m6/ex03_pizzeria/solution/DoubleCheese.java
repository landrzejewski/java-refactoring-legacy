package pl.training.exercises.m6.ex03_pizzeria.solution;

import java.math.BigDecimal;

record DoubleCheese(Pizza inner, Size size) implements Pizza {

    private static final BigDecimal PRICE = new BigDecimal("4.00");
    private static final BigDecimal PRICE_FOR_LARGE = new BigDecimal("6.00");

    @Override
    public BigDecimal price() {
        return inner.price().add(size == Size.L ? PRICE_FOR_LARGE : PRICE);
    }

    @Override
    public String description() {
        return inner.description() + ", podwojny ser";
    }
}

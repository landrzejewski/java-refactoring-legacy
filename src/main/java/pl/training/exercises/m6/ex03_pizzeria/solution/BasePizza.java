package pl.training.exercises.m6.ex03_pizzeria.solution;

import java.math.BigDecimal;

/** Rdzeń: sama pizza z menu w wybranym rozmiarze, bez żadnych flag. */
record BasePizza(String name, Size size, BigDecimal mediumPrice) implements Pizza {

    @Override
    public BigDecimal price() {
        return size.priceFrom(mediumPrice);
    }

    @Override
    public String description() {
        return name + " " + size.label();
    }
}

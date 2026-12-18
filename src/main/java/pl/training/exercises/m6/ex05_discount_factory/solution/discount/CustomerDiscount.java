package pl.training.exercises.m6.ex05_discount_factory.solution.discount;

import java.math.BigDecimal;

/** Rabat zależny od klienta. */
public interface CustomerDiscount {
    BigDecimal applyTo(BigDecimal amount);

    /** Opis do oferty; pusty, gdy rabatu nie ma. */
    String describe();
}

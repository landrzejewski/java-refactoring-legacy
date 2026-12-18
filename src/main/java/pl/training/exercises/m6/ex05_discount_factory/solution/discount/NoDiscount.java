package pl.training.exercises.m6.ex05_discount_factory.solution.discount;

import java.math.BigDecimal;

/** Brak rabatu dla klienta. Widoczny tylko w pakiecie. */
record NoDiscount() implements CustomerDiscount {
    @Override
    public BigDecimal applyTo(BigDecimal amount) {
        return amount;
    }

    @Override
    public String describe() {
        return "";
    }
}

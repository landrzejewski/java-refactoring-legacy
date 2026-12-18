package pl.training.exercises.m6.ex05_discount_factory.start.discount;

import java.math.BigDecimal;

/** Brak rabatu dla klienta. */
public class NoDiscount implements CustomerDiscount {
    @Override
    public BigDecimal applyTo(BigDecimal amount) {
        return amount;
    }

    @Override
    public String describe() {
        return "";
    }
}

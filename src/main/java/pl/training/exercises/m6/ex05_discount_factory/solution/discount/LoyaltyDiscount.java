package pl.training.exercises.m6.ex05_discount_factory.solution.discount;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Rabat stałego klienta: 2% za każde pełne 10 zamówień, najwyżej 10%. Widoczny tylko w pakiecie. */
record LoyaltyDiscount(int percent) implements CustomerDiscount {
    LoyaltyDiscount {
        percent = Math.min(percent, 10);
    }

    static LoyaltyDiscount forOrders(int completedOrders) {
        return new LoyaltyDiscount(completedOrders / 10 * 2);
    }

    @Override
    public BigDecimal applyTo(BigDecimal amount) {
        return amount.subtract(amount.multiply(BigDecimal.valueOf(percent)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
    }

    @Override
    public String describe() {
        return "stały klient -" + percent + "%";
    }
}

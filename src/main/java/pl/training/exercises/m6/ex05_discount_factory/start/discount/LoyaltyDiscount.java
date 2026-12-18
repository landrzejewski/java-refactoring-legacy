package pl.training.exercises.m6.ex05_discount_factory.start.discount;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Rabat stałego klienta: 2% za każde pełne 10 zamówień, najwyżej 10%. */
public class LoyaltyDiscount implements CustomerDiscount {
    private final int percent;

    public LoyaltyDiscount(int completedOrders) {
        this.percent = Math.min(completedOrders / 10 * 2, 10);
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

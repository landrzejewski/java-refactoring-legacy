package pl.training.workshop.m5.s10_compatibility_bridge;

import java.math.BigDecimal;

/** Zamówienie - typ bazowy hierarchii zamówień. Wspólny dla wszystkich wariantów sceny; nie zmieniaj go. */
public abstract class Order {
    private final String number;
    private final BigDecimal total;

    protected Order(String number, BigDecimal total) {
        this.number = number;
        this.total = total;
    }

    public String number() {
        return number;
    }

    public BigDecimal total() {
        return total;
    }
}

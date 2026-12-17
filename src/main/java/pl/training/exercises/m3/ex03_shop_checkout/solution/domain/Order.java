package pl.training.exercises.m3.ex03_shop_checkout.solution.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** Zamówienie i jego reguły cenowe. Nie zna HTTP, bazy ani poczty. */
public record Order(List<OrderLine> lines) {

    private static final BigDecimal DISCOUNT_MIN_SUBTOTAL = new BigDecimal("300.00");
    private static final BigDecimal DISCOUNT_RATE = new BigDecimal("0.10");
    private static final BigDecimal FREE_SHIPPING_MIN_SUBTOTAL = new BigDecimal("150.00");
    private static final BigDecimal SHIPPING_FEE = new BigDecimal("14.99");
    private static final BigDecimal ZERO = new BigDecimal("0.00");

    public Order {
        lines = List.copyOf(lines);
    }

    public BigDecimal subtotal() {
        return lines.stream().map(OrderLine::value).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal discount() {
        BigDecimal subtotal = subtotal();
        boolean discountGranted = subtotal.compareTo(DISCOUNT_MIN_SUBTOTAL) >= 0;
        return discountGranted ? subtotal.multiply(DISCOUNT_RATE).setScale(2, RoundingMode.HALF_UP) : ZERO;
    }

    public BigDecimal shipping() {
        boolean freeShipping = subtotal().compareTo(FREE_SHIPPING_MIN_SUBTOTAL) >= 0;
        return freeShipping ? ZERO : SHIPPING_FEE;
    }

    public BigDecimal total() {
        return subtotal().subtract(discount()).add(shipping());
    }

    public int itemCount() {
        return lines.stream().mapToInt(OrderLine::quantity).sum();
    }
}

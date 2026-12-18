package pl.training.exercises.m7.ex04_free_shipping_rule.solution;

import java.math.BigDecimal;
import java.time.LocalDate;

import pl.training.exercises.m7.ex04_free_shipping_rule.CartView;

/** Podgląd koszyka po refaktoryzacji: koszt dostawy z {@link FreeShipping}. */
public class CartPreview implements CartView {
    // NIE łączyć z PAYMENT_TERM_DAYS: inna wiedza (prawo konsumenckie), ta sama wartość przypadkiem
    private static final int RETURN_WINDOW_DAYS = 14;

    @Override
    public BigDecimal shippingCost(BigDecimal goodsValue) {
        return FreeShipping.costFor(goodsValue);
    }

    @Override
    public LocalDate returnDeadline(LocalDate deliveredOn) {
        return deliveredOn.plusDays(RETURN_WINDOW_DAYS);
    }
}

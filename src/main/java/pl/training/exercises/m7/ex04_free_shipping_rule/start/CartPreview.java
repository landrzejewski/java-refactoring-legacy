package pl.training.exercises.m7.ex04_free_shipping_rule.start;

import java.math.BigDecimal;
import java.time.LocalDate;

import pl.training.exercises.m7.ex04_free_shipping_rule.CartView;

/** Podgląd koszyka. Tu pracujesz. Punkt wejścia: konstruktor bezargumentowy - nie zmieniaj. */
public class CartPreview implements CartView {
    private static final int RETURN_WINDOW_DAYS = 14; // ustawa o prawach konsumenta: 14 dni na odstąpienie

    @Override
    public BigDecimal shippingCost(BigDecimal goodsValue) {
        // darmowa dostawa powyżej 200 zł
        return goodsValue.compareTo(new BigDecimal("200")) > 0 ? new BigDecimal("0.00") : new BigDecimal("14.99");
    }

    @Override
    public LocalDate returnDeadline(LocalDate deliveredOn) {
        return deliveredOn.plusDays(RETURN_WINDOW_DAYS);
    }
}

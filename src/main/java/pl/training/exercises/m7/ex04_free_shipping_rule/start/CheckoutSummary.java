package pl.training.exercises.m7.ex04_free_shipping_rule.start;

import java.math.BigDecimal;

import pl.training.exercises.m7.ex04_free_shipping_rule.CheckoutView;

/** Podsumowanie przed płatnością. Tu pracujesz. Punkt wejścia: konstruktor bezargumentowy - nie zmieniaj. */
public class CheckoutSummary implements CheckoutView {

    @Override
    public BigDecimal amountDue(BigDecimal goodsValue) {
        BigDecimal delivery = new BigDecimal("14.99");
        boolean free = !(goodsValue.compareTo(new BigDecimal("200.00")) <= 0);
        if (free) {
            delivery = BigDecimal.ZERO;
        }
        return goodsValue.add(delivery).setScale(2);
    }
}

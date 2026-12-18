package pl.training.exercises.m7.ex04_free_shipping_rule.solution;

import java.math.BigDecimal;

import pl.training.exercises.m7.ex04_free_shipping_rule.CheckoutView;

/** Podsumowanie przed płatnością po refaktoryzacji. */
public class CheckoutSummary implements CheckoutView {

    @Override
    public BigDecimal amountDue(BigDecimal goodsValue) {
        return goodsValue.add(FreeShipping.costFor(goodsValue)).setScale(2);
    }
}

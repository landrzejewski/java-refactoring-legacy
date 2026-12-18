package pl.training.exercises.m1.ex03_free_shipping_debt.start;

import java.math.BigDecimal;

import pl.training.exercises.m1.ex03_free_shipping_debt.ShippingCost;

/** Koszt dostawy w kasie. */
public class CheckoutShipping implements ShippingCost {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CheckoutShipping() {
    }

    @Override
    public BigDecimal cost(BigDecimal goods) {
        return goods.compareTo(new BigDecimal("200")) < 0 ? new BigDecimal("14.99") : new BigDecimal("0.00");
    }
}

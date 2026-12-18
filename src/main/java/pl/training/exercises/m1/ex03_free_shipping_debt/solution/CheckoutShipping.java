package pl.training.exercises.m1.ex03_free_shipping_debt.solution;

import java.math.BigDecimal;

import pl.training.exercises.m1.ex03_free_shipping_debt.ShippingCost;

/** Koszt dostawy w kasie. Próg pochodzi z {@link FreeShippingThreshold}. */
public class CheckoutShipping implements ShippingCost {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CheckoutShipping() {
    }

    @Override
    public BigDecimal cost(BigDecimal goods) {
        return FreeShippingThreshold.qualifies(goods) ? new BigDecimal("0.00") : new BigDecimal("14.99");
    }
}

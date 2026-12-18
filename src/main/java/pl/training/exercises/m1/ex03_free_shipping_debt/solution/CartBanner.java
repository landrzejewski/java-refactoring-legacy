package pl.training.exercises.m1.ex03_free_shipping_debt.solution;

import java.math.BigDecimal;

import pl.training.exercises.m1.ex03_free_shipping_debt.ShippingBanner;

/** Baner w koszyku. Próg pochodzi z {@link FreeShippingThreshold}. */
public class CartBanner implements ShippingBanner {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CartBanner() {
    }

    @Override
    public String message(BigDecimal goods) {
        if (FreeShippingThreshold.qualifies(goods)) {
            return "Masz darmową dostawę!";
        }
        return "Brakuje Ci " + FreeShippingThreshold.missing(goods) + " zł do darmowej dostawy";
    }
}

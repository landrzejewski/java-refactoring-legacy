package pl.training.exercises.m1.ex03_free_shipping_debt.start;

import java.math.BigDecimal;

import pl.training.exercises.m1.ex03_free_shipping_debt.ShippingBanner;

/** Baner w koszyku, który zachęca do dobrania towaru do progu darmowej dostawy. */
public class CartBanner implements ShippingBanner {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CartBanner() {
    }

    @Override
    public String message(BigDecimal goods) {
        if (goods.compareTo(new BigDecimal("200.00")) >= 0) {
            return "Masz darmową dostawę!";
        }
        return "Brakuje Ci " + new BigDecimal("200.00").subtract(goods) + " zł do darmowej dostawy";
    }
}

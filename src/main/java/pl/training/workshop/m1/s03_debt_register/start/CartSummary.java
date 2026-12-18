package pl.training.workshop.m1.s03_debt_register.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m1.s03_debt_register.CartSummaryView;

/** Baner w koszyku. Zespół frontu potrzebował kwoty rabatu, więc policzył ją sam. */
public class CartSummary implements CartSummaryView {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CartSummary() {
    }

    @Override
    public String banner(BigDecimal goods, int paidOrders) {
        if (paidOrders >= 10) {
            BigDecimal discount = goods.multiply(new BigDecimal("0.05")).setScale(2, RoundingMode.HALF_UP);
            return "Jako stały klient oszczędzasz " + discount + " zł";
        }
        return "Jeszcze " + (10 - paidOrders) + " zamówień do rabatu stałego klienta";
    }
}

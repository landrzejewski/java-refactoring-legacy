package pl.training.exercises.m2.ex06_shipping_fee_mutants.start;

import java.math.BigDecimal;

import pl.training.exercises.m2.ex06_shipping_fee_mutants.ShippingFees;

/**
 * Start: opłata za dostawę. Darmowa od 200.00 zł włącznie, potem progi wagowe: do 5 kg włącznie 14.99,
 * do 20 kg włącznie 24.99, powyżej 49.99. Cztery przypadki z {@code ShippingFeeCases.STARTER} dają 100% pokrycia
 * linii i gałęzi - sprawdź, ile mutantów zabijają.
 */
public class ShippingFeePolicy implements ShippingFees {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShippingFeePolicy() {
    }

    @Override
    public BigDecimal fee(BigDecimal orderValue, double weightKg) {
        if (orderValue.compareTo(new BigDecimal("200.00")) >= 0) {
            return new BigDecimal("0.00");
        }
        if (weightKg <= 5) {
            return new BigDecimal("14.99");
        }
        if (weightKg <= 20) {
            return new BigDecimal("24.99");
        }
        return new BigDecimal("49.99");
    }
}

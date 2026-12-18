package pl.training.exercises.m1.ex03_free_shipping_debt.solution;

import java.util.OptionalInt;

import pl.training.workshop.m1.s03_debt_register.register.DebtItem;

/**
 * Pozycja rejestru długu dla progu darmowej dostawy: 0,5 dnia odsetek x 3 zmiany x 4 kwartały = 6 dni
 * w roku wobec kapitału 0,5-1 dnia, więc decyzja to spłata.
 */
public final class FreeShippingDebt {

    private FreeShippingDebt() {
    }

    public static DebtItem item() {
        return new DebtItem(
                "próg darmowej dostawy zapisany w CartBanner i CheckoutShipping, różnie (>= 200.00 i < 200)",
                "SHOP-377: po zmianie progu na 250 zł tylko w kasie baner pokazywał „Masz darmową dostawę!”, "
                        + "a kasa doliczała 14,99 zł; ok. 0,5 dnia na każdą zmianę progu",
                0.5, 1, 0.5, OptionalInt.of(3),
                "zespół koszyka, przegląd po akcji świątecznej");
    }
}

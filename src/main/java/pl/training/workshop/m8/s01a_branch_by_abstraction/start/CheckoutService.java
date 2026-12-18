package pl.training.workshop.m8.s01a_branch_by_abstraction.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Properties;

import pl.training.workshop.m8.s01a_branch_by_abstraction.Cart;
import pl.training.workshop.m8.s01a_branch_by_abstraction.CartLine;
import pl.training.workshop.m8.s01a_branch_by_abstraction.Checkout;
import pl.training.workshop.m8.s01a_branch_by_abstraction.Quote;

/**
 * Start: wycena koszyka z kosztem dostawy liczonym w środku metody, na {@code double}, według cennika
 * przewoźnika z 2019 roku.
 *
 * <p>Przewoźnik zmienia cennik. Nowe reguły trzeba wdrożyć bez długiej gałęzi i bez dnia, w którym stary
 * cennik znika, a nowy jeszcze nie działa. Dziś nie ma miejsca, w którym dałoby się wybrać jeden z dwóch
 * cenników: obliczenie jest wklejone w {@link #quote(Cart)}.
 */
public class CheckoutService implements Checkout {
    private final Properties config;

    /**
     * Punkt wejścia używany przez testy – nie zmieniaj sygnatury.
     *
     * @param config konfiguracja sklepu (klucz -&gt; wartość), podawana z zewnątrz; start jej jeszcze nie czyta
     */
    public CheckoutService(Properties config) {
        this.config = config;
    }

    @Override
    public Quote quote(Cart cart) {
        BigDecimal items = BigDecimal.ZERO;
        int grams = 0;
        for (CartLine line : cart.lines()) {
            items = items.add(line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())));
            grams += line.weightGrams() * line.quantity();
        }
        // koszt dostawy - cennik przewoźnika z 2019 r.
        double kg = grams / 1000.0;
        double fee;
        if (items.doubleValue() >= 200) {
            fee = 0;
        } else if (kg <= 1) {
            fee = 9.99;
        } else if (kg <= 5) {
            fee = 14.99;
        } else {
            fee = 14.99 + Math.ceil(kg - 5) * 2.5;
        }
        if (cart.express()) {
            fee += 19.9;
        }
        fee = Math.round(fee * 100) / 100.0;
        BigDecimal shipping = BigDecimal.valueOf(fee).setScale(2, RoundingMode.HALF_UP);
        return new Quote(items, shipping, items.add(shipping));
    }
}

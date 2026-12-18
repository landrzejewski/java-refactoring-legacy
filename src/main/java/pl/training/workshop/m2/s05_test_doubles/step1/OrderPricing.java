package pl.training.workshop.m2.s05_test_doubles.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m2.s05_test_doubles.Cart;
import pl.training.workshop.m2.s05_test_doubles.CartLine;
import pl.training.workshop.m2.s05_test_doubles.TaxRates;

/**
 * Cena zamówienia wyodrębniona z {@code CheckoutService} (Extract Class).
 *
 * <p>Kwota brutto liczona jest teraz na pozycję, bo następna zmiana wprowadzi stawki zależne od kategorii
 * towaru. Wynik się nie zmienia: mnożenie {@link BigDecimal} jest dokładne, więc suma brutto pozycji równa
 * się brutto sumy, a zaokrąglenie jest jedno, na końcu. Zmienia się liczba wywołań {@link TaxRates}
 * (raz na pozycję zamiast raz na koszyk) - test z mockiem stawek zgłosi fałszywy alarm.
 */
class OrderPricing {
    private final TaxRates rates;

    OrderPricing(TaxRates rates) {
        this.rates = rates;
    }

    BigDecimal total(Cart cart) {
        BigDecimal gross = BigDecimal.ZERO;
        for (CartLine line : cart.lines()) {
            BigDecimal net = line.unitNet().multiply(BigDecimal.valueOf(line.quantity()));
            gross = gross.add(net.add(net.multiply(rates.rateFor(cart.country()))));
        }
        return gross.setScale(2, RoundingMode.HALF_UP);
    }
}

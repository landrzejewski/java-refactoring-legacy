package pl.training.workshop.m6.s14_singleton.step4;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import pl.training.workshop.m6.s14_singleton.GrossPrices;
import pl.training.workshop.m6.s14_singleton.TaxRates;

/** Krok 4: cena brutto; stawki tylko z konstruktora. */
public class PriceCalculator implements GrossPrices {
    private final TaxRates rates;

    /** Zależność jawna w sygnaturze: test może podać własne stawki. */
    public PriceCalculator(TaxRates rates) {
        this.rates = Objects.requireNonNull(rates);
    }

    @Override
    public BigDecimal grossPrice(String category, BigDecimal net) {
        BigDecimal rate = rates.rateFor(category);
        return net.add(net.multiply(rate)).setScale(2, RoundingMode.HALF_UP);
    }
}

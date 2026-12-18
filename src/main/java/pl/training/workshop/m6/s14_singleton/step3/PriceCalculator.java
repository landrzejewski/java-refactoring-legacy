package pl.training.workshop.m6.s14_singleton.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import pl.training.workshop.m6.s14_singleton.GrossPrices;
import pl.training.workshop.m6.s14_singleton.TaxRates;

/**
 * Krok 1: konstruktor z parametrem {@link TaxRates}, a stary konstruktor przekazuje do niego {@code getInstance()}
 * (slajd „Usunięcie Singletona (Inline Singleton)”, ruch 1). Klienci jeszcze się nie zmieniają.
 */
public class PriceCalculator implements GrossPrices {
    private final TaxRates rates;

    /** Stary konstruktor: dotychczasowi klienci bez zmian. Przekazuje SAM rejestr, a nie kopię jego stawek. */
    public PriceCalculator() {
        this(TaxRegistry.getInstance());
    }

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

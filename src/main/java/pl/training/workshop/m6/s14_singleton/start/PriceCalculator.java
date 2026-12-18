package pl.training.workshop.m6.s14_singleton.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m6.s14_singleton.GrossPrices;

/** Cena brutto na stronie produktu. Zależność od rejestru stawek ukryta w treści metody. */
public class PriceCalculator implements GrossPrices {

    @Override
    public BigDecimal grossPrice(String category, BigDecimal net) {
        BigDecimal rate = TaxRegistry.getInstance().rateFor(category);
        return net.add(net.multiply(rate)).setScale(2, RoundingMode.HALF_UP);
    }
}

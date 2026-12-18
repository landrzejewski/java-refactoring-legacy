package pl.training.workshop.m6.s14_singleton.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import pl.training.workshop.m6.s14_singleton.TaxRates;

/**
 * Krok 2: to samo co w kroku 1 dla {@code PriceCalculator} - konstruktor z parametrem, stary deleguje do
 * {@code getInstance()}. Jedna klasa na krok: po każdej testy.
 */
public class InvoiceService {
    private final TaxRates rates;

    /** Stary konstruktor: dotychczasowi klienci bez zmian. Przekazuje SAM rejestr, a nie kopię jego stawek. */
    public InvoiceService() {
        this(TaxRegistry.getInstance());
    }

    /** Zależność jawna w sygnaturze: test może podać własne stawki. */
    public InvoiceService(TaxRates rates) {
        this.rates = Objects.requireNonNull(rates);
    }

    public String invoiceLine(String sku, String category, BigDecimal net) {
        BigDecimal rate = rates.rateFor(category);
        BigDecimal vat = net.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        return sku + " net " + net + " VAT " + rate.movePointRight(2).stripTrailingZeros().toPlainString() + "% "
                + vat + " gross " + net.add(vat);
    }
}

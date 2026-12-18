package pl.training.workshop.m6.s14_singleton.step4;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import pl.training.workshop.m6.s14_singleton.TaxRates;

/** Krok 4: linie faktury; stawki tylko z konstruktora. */
public class InvoiceService {
    private final TaxRates rates;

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

package pl.training.exercises.m8.ex01a_tax_engine.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Properties;

import pl.training.exercises.m8.ex01a_tax_engine.Invoice;
import pl.training.exercises.m8.ex01a_tax_engine.InvoiceLine;
import pl.training.exercises.m8.ex01a_tax_engine.InvoiceTotals;
import pl.training.exercises.m8.ex01a_tax_engine.Invoicing;
import pl.training.exercises.m8.ex01a_tax_engine.Money;

/**
 * Rozwiązanie: klient korzysta z {@link TaxCalculator}, a przełącznik {@code tax.engine} wybiera implementację
 * w jednym miejscu. Domyślnie LEGACY: nowa reguła jest wdrożona, ale nie wydana.
 */
public class InvoiceService implements Invoicing {
    private final Properties config;
    private final TaxCalculator taxCalculator;

    /**
     * Punkt wejścia używany przez testy – nie zmieniaj sygnatury.
     *
     * @param config konfiguracja (klucz -&gt; wartość)
     */
    public InvoiceService(Properties config) {
        this.config = config;
        this.taxCalculator = switch (TaxEngine.valueOf(config.getProperty("tax.engine", "LEGACY"))) {
            case LEGACY -> new LegacyTaxCalculator();   // dotychczasowy kod przeniesiony bez zmian
            case RULES -> new RulesTaxCalculator();     // nowa implementacja
        };
    }

    @Override
    public InvoiceTotals totals(Invoice invoice) {
        double net = 0;
        for (InvoiceLine line : invoice.lines()) {
            net += line.unitNet().doubleValue() * line.quantity();
        }
        BigDecimal netAmount = BigDecimal.valueOf(Math.round(net * 100) / 100.0).setScale(2, RoundingMode.HALF_UP);
        Money tax = taxCalculator.taxFor(invoice);
        return new InvoiceTotals(Money.pln(netAmount), tax, Money.pln(netAmount.add(tax.amount())));
    }
}

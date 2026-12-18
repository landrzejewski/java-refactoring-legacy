package pl.training.exercises.m8.ex01a_tax_engine.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Properties;

import pl.training.exercises.m8.ex01a_tax_engine.Invoice;
import pl.training.exercises.m8.ex01a_tax_engine.InvoiceLine;
import pl.training.exercises.m8.ex01a_tax_engine.InvoiceTotals;
import pl.training.exercises.m8.ex01a_tax_engine.Invoicing;
import pl.training.exercises.m8.ex01a_tax_engine.Money;

/**
 * Start: VAT liczony w środku metody, na {@code double}, zaokrąglany osobno w każdej linii - tak jak
 * w {@code ShopManager.issueInvoice}. Księgowość chce przejść na liczenie VAT od sumy netto w każdej
 * stawce, ale nie w jednym dniu dla wszystkich i z możliwością powrotu.
 */
public class InvoiceService implements Invoicing {
    private final Properties config;

    /**
     * Punkt wejścia używany przez testy – nie zmieniaj sygnatury.
     *
     * @param config konfiguracja (klucz -&gt; wartość); start jej nie czyta
     */
    public InvoiceService(Properties config) {
        this.config = config;
    }

    @Override
    public InvoiceTotals totals(Invoice invoice) {
        double net = 0;
        double tax = 0;
        for (InvoiceLine line : invoice.lines()) {
            double lineNet = line.unitNet().doubleValue() * line.quantity();
            double rate = line.reducedRate() ? 0.05 : 0.23;
            net += lineNet;
            tax += Math.round(lineNet * rate * 100) / 100.0;
        }
        BigDecimal netAmount = BigDecimal.valueOf(Math.round(net * 100) / 100.0).setScale(2, RoundingMode.HALF_UP);
        BigDecimal taxAmount = BigDecimal.valueOf(Math.round(tax * 100) / 100.0).setScale(2, RoundingMode.HALF_UP);
        return new InvoiceTotals(Money.pln(netAmount), Money.pln(taxAmount), Money.pln(netAmount.add(taxAmount)));
    }
}

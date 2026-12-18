package pl.training.workshop.m1.s07_rewrite_vs_refactor.step3;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m1.s07_rewrite_vs_refactor.InvoiceCalculation;
import pl.training.workshop.m1.s07_rewrite_vs_refactor.InvoiceLine;
import pl.training.workshop.m1.s07_rewrite_vs_refactor.InvoiceTotals;

/**
 * Krok 3: opakowanie interfejsem (strategia pośrednia, slajd 1.7). Klienci rozmawiają z
 * {@link InvoiceCalculation}, a za granicą działa stary kalkulator - bez zmian. Ta sama granica pozwala później
 * podstawić nową implementację i porównać ją ze starą (RewriteGapTest), zanim cokolwiek zostanie przełączone.
 *
 * <p>Ryzyko tej strategii: utrwalenie starego modelu. Tablice {@code Object[]} zostają w środku i nie wolno
 * im wyciec przez interfejs.
 */
public class LegacyInvoiceCalculation implements InvoiceCalculation {
    private final InvoiceCalculator legacy;

    public LegacyInvoiceCalculation(InvoiceCalculator legacy) {
        this.legacy = legacy;
    }

    @Override
    public InvoiceTotals calculate(List<InvoiceLine> lines, String buyerVatId) {
        List<Object[]> rows = lines.stream()
                .map(line -> new Object[] {line.sku(), line.net(), line.category().legacyCode()})
                .toList();
        BigDecimal[] totals = legacy.calculate(rows, buyerVatId);
        return new InvoiceTotals(totals[0], totals[1], totals[2]);
    }
}

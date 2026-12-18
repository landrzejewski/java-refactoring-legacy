package pl.training.workshop.m1.s07_rewrite_vs_refactor;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Pomocnik testów: wywołuje stary interfejs {@code calculate(List<Object[]>, String)} przez
 * {@link InvoiceCalculation}. W start, step1 i step2 to jedyny sposób, żeby kontrakt rozmawiał ze starym kodem.
 * Od step3 tę samą pracę wykonuje produkcyjny {@code LegacyInvoiceCalculation}.
 */
final class LegacyApi {

    private LegacyApi() {
    }

    static InvoiceCalculation wrap(BiFunction<List<Object[]>, String, BigDecimal[]> legacy) {
        return (lines, buyerVatId) -> {
            List<Object[]> rows = lines.stream()
                    .map(line -> new Object[] {line.sku(), line.net(), line.category().legacyCode()})
                    .toList();
            BigDecimal[] totals = legacy.apply(rows, buyerVatId);
            return new InvoiceTotals(totals[0], totals[1], totals[2]);
        };
    }
}

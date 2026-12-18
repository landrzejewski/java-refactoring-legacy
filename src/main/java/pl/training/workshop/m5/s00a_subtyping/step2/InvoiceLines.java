package pl.training.workshop.m5.s00a_subtyping.step2;

import java.math.BigDecimal;
import java.util.List;

/**
 * Krok 2: wspólny kod faktury i faktury archiwalnej jako współpracownik, a nie klasa bazowa (slajd
 * „Dziedziczenie implementacji i podtypowanie”: wspólnemu kodowi wystarcza wspólny współpracownik).
 * Wartość niezmienna, bez wiedzy o wysyłce i korektach.
 */
final class InvoiceLines {
    private final List<BigDecimal> amounts;

    InvoiceLines(List<BigDecimal> amounts) {
        this.amounts = List.copyOf(amounts);
    }

    BigDecimal total() {
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal amount : amounts) {
            total = total.add(amount);
        }
        return total;
    }
}

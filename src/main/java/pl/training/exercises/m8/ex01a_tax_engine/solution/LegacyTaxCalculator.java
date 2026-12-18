package pl.training.exercises.m8.ex01a_tax_engine.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.exercises.m8.ex01a_tax_engine.Invoice;
import pl.training.exercises.m8.ex01a_tax_engine.InvoiceLine;
import pl.training.exercises.m8.ex01a_tax_engine.Money;

/** Dotychczasowe obliczenie przeniesione bez zmian: {@code double} i zaokrąglenie w każdej linii. */
final class LegacyTaxCalculator implements TaxCalculator {
    @Override
    public Money taxFor(Invoice invoice) {
        double tax = 0;
        for (InvoiceLine line : invoice.lines()) {
            double lineNet = line.unitNet().doubleValue() * line.quantity();
            double rate = line.reducedRate() ? 0.05 : 0.23;
            tax += Math.round(lineNet * rate * 100) / 100.0;
        }
        return Money.pln(BigDecimal.valueOf(Math.round(tax * 100) / 100.0).setScale(2, RoundingMode.HALF_UP));
    }
}

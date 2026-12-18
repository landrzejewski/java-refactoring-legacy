package pl.training.exercises.m8.ex01a_tax_engine.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.exercises.m8.ex01a_tax_engine.Invoice;
import pl.training.exercises.m8.ex01a_tax_engine.InvoiceLine;
import pl.training.exercises.m8.ex01a_tax_engine.Money;

/** Nowa reguła: VAT od sumy netto w każdej stawce, jedno zaokrąglenie na stawkę. */
final class RulesTaxCalculator implements TaxCalculator {
    private static final BigDecimal REDUCED = new BigDecimal("0.05");
    private static final BigDecimal STANDARD = new BigDecimal("0.23");

    @Override
    public Money taxFor(Invoice invoice) {
        BigDecimal reducedNet = BigDecimal.ZERO;
        BigDecimal standardNet = BigDecimal.ZERO;
        for (InvoiceLine line : invoice.lines()) {
            BigDecimal lineNet = line.unitNet().multiply(BigDecimal.valueOf(line.quantity()));
            if (line.reducedRate()) {
                reducedNet = reducedNet.add(lineNet);
            } else {
                standardNet = standardNet.add(lineNet);
            }
        }
        return Money.pln(taxAt(reducedNet, REDUCED).add(taxAt(standardNet, STANDARD)));
    }

    private static BigDecimal taxAt(BigDecimal net, BigDecimal rate) {
        return net.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
}

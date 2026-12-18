package pl.training.workshop.m1.s07_rewrite_vs_refactor;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m1.s07_rewrite_vs_refactor.step3.InvoiceCalculator;
import pl.training.workshop.m1.s07_rewrite_vs_refactor.step3.LegacyInvoiceCalculation;

/** Od kroku 3 kontrakt rozmawia ze starym kodem przez produkcyjne opakowanie, a nie przez pomocnika testów. */
@DisplayName("m1/s07 step3")
final class Step3Test extends InvoiceRulesContractTest {
    @Override
    protected InvoiceCalculation calculation() {
        return new LegacyInvoiceCalculation(new InvoiceCalculator());
    }
}

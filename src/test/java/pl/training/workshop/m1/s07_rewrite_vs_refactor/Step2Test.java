package pl.training.workshop.m1.s07_rewrite_vs_refactor;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/s07 step2")
final class Step2Test extends InvoiceRulesContractTest {
    @Override
    protected InvoiceCalculation calculation() {
        return LegacyApi.wrap(new pl.training.workshop.m1.s07_rewrite_vs_refactor.step2.InvoiceCalculator()::calculate);
    }
}

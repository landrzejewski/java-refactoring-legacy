package pl.training.workshop.m1.s07_rewrite_vs_refactor;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/s07 start")
final class StartTest extends InvoiceRulesContractTest {
    @Override
    protected InvoiceCalculation calculation() {
        return LegacyApi.wrap(new pl.training.workshop.m1.s07_rewrite_vs_refactor.start.InvoiceCalculator()::calculate);
    }
}

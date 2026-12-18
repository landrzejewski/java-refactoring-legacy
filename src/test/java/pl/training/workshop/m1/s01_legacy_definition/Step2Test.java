package pl.training.workshop.m1.s01_legacy_definition;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/s01 step2")
final class Step2Test extends OrderTotalsContractTest {
    @Override
    protected TotalsCalculation totals() {
        return new pl.training.workshop.m1.s01_legacy_definition.step2.OrderTotals();
    }

    @Override
    protected ConfirmationText mail() {
        return new pl.training.workshop.m1.s01_legacy_definition.step2.OrderConfirmationMail();
    }
}

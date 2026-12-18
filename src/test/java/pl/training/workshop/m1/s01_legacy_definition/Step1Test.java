package pl.training.workshop.m1.s01_legacy_definition;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/s01 step1")
final class Step1Test extends OrderTotalsContractTest {
    @Override
    protected TotalsCalculation totals() {
        return new pl.training.workshop.m1.s01_legacy_definition.step1.OrderTotals();
    }

    @Override
    protected ConfirmationText mail() {
        return new pl.training.workshop.m1.s01_legacy_definition.step1.OrderConfirmationMail();
    }
}

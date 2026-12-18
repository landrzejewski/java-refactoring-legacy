package pl.training.workshop.m1.s01_legacy_definition;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/s01 start")
final class StartTest extends OrderTotalsContractTest {
    @Override
    protected TotalsCalculation totals() {
        return new pl.training.workshop.m1.s01_legacy_definition.start.OrderTotals();
    }

    @Override
    protected ConfirmationText mail() {
        return new pl.training.workshop.m1.s01_legacy_definition.start.OrderConfirmationMail();
    }
}

package pl.training.workshop.m7.s02_method_object;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s02 step4")
final class Step4Test extends OrderTotalsContractTest {
    @Override
    protected TotalsCalculator newService() {
        return new pl.training.workshop.m7.s02_method_object.step4.OrderTotalsService();
    }
}

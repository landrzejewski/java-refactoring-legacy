package pl.training.workshop.m7.s02_method_object;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s02 step3")
final class Step3Test extends OrderTotalsContractTest {
    @Override
    protected TotalsCalculator newService() {
        return new pl.training.workshop.m7.s02_method_object.step3.OrderTotalsService();
    }
}

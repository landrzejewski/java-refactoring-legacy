package pl.training.workshop.m7.s02_method_object;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s02 step1")
final class Step1Test extends OrderTotalsContractTest {
    @Override
    protected TotalsCalculator newService() {
        return new pl.training.workshop.m7.s02_method_object.step1.OrderTotalsService();
    }
}

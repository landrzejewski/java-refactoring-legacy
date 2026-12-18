package pl.training.exercises.m4.ex05_delivery_sla;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/ex05 solution")
final class SolutionTest extends DeliveriesContractTest {
    @Override
    protected Deliveries newDeliveries() {
        return new pl.training.exercises.m4.ex05_delivery_sla.solution.ShippingModule();
    }
}

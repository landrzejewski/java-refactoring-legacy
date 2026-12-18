package pl.training.exercises.m3.ex00_delivery_zones;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/ex00 solution")
final class SolutionTest extends DeliveryDocumentsContractTest {
    @Override
    protected DeliveryDocuments delivery() {
        return new pl.training.exercises.m3.ex00_delivery_zones.solution.Delivery();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m3.ex00_delivery_zones.solution";
    }

    @Override
    protected int filesKnowingEuPrice() {
        return 1;
    }
}

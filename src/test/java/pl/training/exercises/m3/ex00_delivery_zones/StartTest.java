package pl.training.exercises.m3.ex00_delivery_zones;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/ex00 start")
final class StartTest extends DeliveryDocumentsContractTest {
    @Override
    protected DeliveryDocuments delivery() {
        return new pl.training.exercises.m3.ex00_delivery_zones.start.Delivery();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m3.ex00_delivery_zones.start";
    }

    @Override
    protected int filesKnowingEuPrice() {
        return 3;
    }
}

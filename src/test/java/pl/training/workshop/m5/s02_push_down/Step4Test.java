package pl.training.workshop.m5.s02_push_down;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s02_push_down.step4.Catalog;

@DisplayName("m5/s02 step4")
final class Step4Test extends PushDownContractTest {
    @Override
    protected CatalogOperations newCatalog() {
        return new Catalog();
    }
}

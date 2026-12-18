package pl.training.workshop.m5.s02_push_down;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s02_push_down.step2.Catalog;

@DisplayName("m5/s02 step2")
final class Step2Test extends PushDownContractTest {
    @Override
    protected CatalogOperations newCatalog() {
        return new Catalog();
    }
}

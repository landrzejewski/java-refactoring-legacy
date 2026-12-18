package pl.training.workshop.m5.s02_push_down;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s02_push_down.step3.Catalog;

@DisplayName("m5/s02 step3")
final class Step3Test extends PushDownContractTest {
    @Override
    protected CatalogOperations newCatalog() {
        return new Catalog();
    }
}

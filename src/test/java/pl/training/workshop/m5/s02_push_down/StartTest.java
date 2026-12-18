package pl.training.workshop.m5.s02_push_down;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s02_push_down.start.Catalog;

@DisplayName("m5/s02 start")
final class StartTest extends PushDownContractTest {
    @Override
    protected CatalogOperations newCatalog() {
        return new Catalog();
    }
}

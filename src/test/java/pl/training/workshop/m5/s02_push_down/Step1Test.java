package pl.training.workshop.m5.s02_push_down;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s02_push_down.step1.Catalog;

@DisplayName("m5/s02 step1")
final class Step1Test extends PushDownContractTest {
    @Override
    protected CatalogOperations newCatalog() {
        return new Catalog();
    }
}

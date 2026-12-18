package pl.training.exercises.m7.ex09_catalog_negatives;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/ex09 start")
final class StartTest extends CatalogContractTest {
    @Override
    protected CatalogOperations newCatalog() {
        return new pl.training.exercises.m7.ex09_catalog_negatives.start.Catalog();
    }
}

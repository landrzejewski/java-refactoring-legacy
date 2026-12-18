package pl.training.workshop.m6.s13_one_many;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s13 start")
final class StartTest extends ProductSearchContractTest {
    @Override
    protected ProductSearch newSearch(List<Product> products) {
        return new pl.training.workshop.m6.s13_one_many.start.CatalogSearchPage(products);
    }
}

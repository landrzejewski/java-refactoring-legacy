package pl.training.workshop.m6.s13_one_many;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/s13 step1")
final class Step1Test extends ProductSearchContractTest {
    @Override
    protected ProductSearch newSearch(List<Product> products) {
        return new pl.training.workshop.m6.s13_one_many.step1.CatalogSearchPage(products);
    }

    @Override
    protected Spec allOf(List<Spec> specs) {
        return new pl.training.workshop.m6.s13_one_many.step1.AllOf(specs);
    }
}

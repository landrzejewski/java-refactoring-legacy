package pl.training.exercises.m6.ex04_product_query_builder;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex04 solution")
final class SolutionTest extends CatalogQueriesContractTest {
    @Override
    protected CatalogQueries newCatalog() {
        return new pl.training.exercises.m6.ex04_product_query_builder.solution.CatalogController();
    }
}

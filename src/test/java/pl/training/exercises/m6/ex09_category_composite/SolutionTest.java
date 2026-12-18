package pl.training.exercises.m6.ex09_category_composite;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex09 solution")
final class SolutionTest extends CategoryMenuContractTest {
    @Override
    protected CategoryMenu newMenu(List<CatalogEntry> entries) {
        return new pl.training.exercises.m6.ex09_category_composite.solution.CatalogCategories(entries);
    }
}

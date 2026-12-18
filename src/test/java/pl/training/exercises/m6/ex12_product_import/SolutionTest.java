package pl.training.exercises.m6.ex12_product_import;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex12 solution")
final class SolutionTest extends ProductImportContractTest {
    @Override
    protected ProductImport newCsvImporter(ProductStore store) {
        return new pl.training.exercises.m6.ex12_product_import.solution.CsvProductImporter(store);
    }

    @Override
    protected ProductImport newJsonImporter(ProductStore store) {
        return new pl.training.exercises.m6.ex12_product_import.solution.JsonProductImporter(store);
    }
}

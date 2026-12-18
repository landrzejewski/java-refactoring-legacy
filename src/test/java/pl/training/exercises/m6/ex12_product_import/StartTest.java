package pl.training.exercises.m6.ex12_product_import;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex12 start")
final class StartTest extends ProductImportContractTest {
    @Override
    protected ProductImport newCsvImporter(ProductStore store) {
        return new pl.training.exercises.m6.ex12_product_import.start.CsvProductImporter(store);
    }

    @Override
    protected ProductImport newJsonImporter(ProductStore store) {
        return new pl.training.exercises.m6.ex12_product_import.start.JsonProductImporter(store);
    }
}

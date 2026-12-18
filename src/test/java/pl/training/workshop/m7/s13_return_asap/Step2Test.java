package pl.training.workshop.m7.s13_return_asap;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s13 step2")
final class Step2Test extends CatalogSearchContractTest {
    @Override
    protected SkuSearch newSearch(List<CatalogItem> items, List<String> searchLog) {
        return new pl.training.workshop.m7.s13_return_asap.step2.CatalogSearch(items, searchLog);
    }
}

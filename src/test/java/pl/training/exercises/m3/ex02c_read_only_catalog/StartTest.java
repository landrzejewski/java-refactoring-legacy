package pl.training.exercises.m3.ex02c_read_only_catalog;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/ex02c start")
final class StartTest extends CatalogsContractTest {
    @Override
    protected Catalogs shop() {
        return new pl.training.exercises.m3.ex02c_read_only_catalog.start.Shop();
    }

    @Override
    protected List<EditableView> editableSubtypes(Map<String, BigDecimal> prices) {
        return pl.training.exercises.m3.ex02c_read_only_catalog.start.CatalogTypes.editableSubtypes(prices);
    }

    @Override
    protected Set<String> knownViolations() {
        return Set.of("ReadOnlyCatalog");
    }
}

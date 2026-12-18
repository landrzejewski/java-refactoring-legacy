package pl.training.exercises.m8.ex06_price_json;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/ex06 start")
final class StartTest extends PriceJsonContractTest {
    @Override
    protected Prices prices(ProductTable table) {
        return pl.training.exercises.m8.ex06_price_json.start.ProductPrices.create(table);
    }
}

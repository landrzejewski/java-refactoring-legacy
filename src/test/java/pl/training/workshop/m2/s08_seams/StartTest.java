package pl.training.workshop.m2.s08_seams;

import org.junit.jupiter.api.DisplayName;

/** Start nie ma szwów: testy obserwacji są pomijane, zostaje dowód, że kodu nie da się uruchomić. */
@DisplayName("m2/s08 start")
final class StartTest extends SeamsContractTest {
    @Override
    protected SalesReport newProductionReport() {
        return new pl.training.workshop.m2.s08_seams.start.DailySalesReport();
    }
}

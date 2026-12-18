package pl.training.workshop.m3.s02a_srp;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s02a start")
final class StartTest extends ReportsContractTest {
    @Override
    protected RevenueReport accounting() {
        return pl.training.workshop.m3.s02a_srp.start.Reports.forAccounting();
    }

    @Override
    protected BestsellerReport sales() {
        return pl.training.workshop.m3.s02a_srp.start.Reports.forSales();
    }
}

package pl.training.workshop.m3.s02a_srp;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s02a step2")
final class Step2Test extends ReportsContractTest {
    @Override
    protected RevenueReport accounting() {
        return pl.training.workshop.m3.s02a_srp.step2.Reports.forAccounting();
    }

    @Override
    protected BestsellerReport sales() {
        return pl.training.workshop.m3.s02a_srp.step2.Reports.forSales();
    }
}

package pl.training.workshop.m3.s02a_srp;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s02a step1")
final class Step1Test extends ReportsContractTest {
    @Override
    protected RevenueReport accounting() {
        return pl.training.workshop.m3.s02a_srp.step1.Reports.forAccounting();
    }

    @Override
    protected BestsellerReport sales() {
        return pl.training.workshop.m3.s02a_srp.step1.Reports.forSales();
    }
}

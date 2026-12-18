package pl.training.workshop.m3.s02a_srp;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s02a step3")
final class Step3Test extends ReportsContractTest {
    @Override
    protected RevenueReport accounting() {
        return pl.training.workshop.m3.s02a_srp.step3.Reports.forAccounting();
    }

    @Override
    protected BestsellerReport sales() {
        return pl.training.workshop.m3.s02a_srp.step3.Reports.forSales();
    }

    /** Zmiana zlecona przez dział sprzedaży: to już nie refaktoryzacja - osobny commit i osobny test. */
    @Override
    protected boolean rankingIncludesShipping() {
        return true;
    }
}

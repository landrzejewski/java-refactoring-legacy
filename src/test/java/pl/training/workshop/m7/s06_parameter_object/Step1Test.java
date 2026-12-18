package pl.training.workshop.m7.s06_parameter_object;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s06 step1")
final class Step1Test extends SalesStatisticsContractTest {
    @Override
    protected SalesPanel panel(List<Sale> ledger) {
        return new pl.training.workshop.m7.s06_parameter_object.step1.SalesDashboard(new pl.training.workshop.m7.s06_parameter_object.step1.SalesStatistics(ledger));
    }
}

package pl.training.workshop.m7.s06_parameter_object;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s06 start")
final class StartTest extends SalesStatisticsContractTest {
    @Override
    protected SalesPanel panel(List<Sale> ledger) {
        return new pl.training.workshop.m7.s06_parameter_object.start.SalesDashboard(new pl.training.workshop.m7.s06_parameter_object.start.SalesStatistics(ledger));
    }
}

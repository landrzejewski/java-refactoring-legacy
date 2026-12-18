package pl.training.workshop.m7.s06_parameter_object;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/s06 step3")
final class Step3Test extends SalesStatisticsContractTest {
    @Override
    protected SalesPanel panel(List<Sale> ledger) {
        return new pl.training.workshop.m7.s06_parameter_object.step3.SalesDashboard(new pl.training.workshop.m7.s06_parameter_object.step3.SalesStatistics(ledger));
    }
}

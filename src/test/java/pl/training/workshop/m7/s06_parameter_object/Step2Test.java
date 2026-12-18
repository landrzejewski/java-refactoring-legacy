package pl.training.workshop.m7.s06_parameter_object;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m7/s06 step2")
final class Step2Test extends SalesStatisticsContractTest {
    @Override
    protected SalesPanel panel(List<Sale> ledger) {
        return new pl.training.workshop.m7.s06_parameter_object.step2.SalesDashboard(new pl.training.workshop.m7.s06_parameter_object.step2.SalesStatistics(ledger));
    }

    @Test
    @SuppressWarnings("deprecation")
    @DisplayName("okres przejściowy: stara i nowa sygnatura dają te same wyniki")
    void oldAndNewSignaturesAgree() {
        var statistics = new pl.training.workshop.m7.s06_parameter_object.step2.SalesStatistics(LEDGER);
        var period = new pl.training.workshop.m7.s06_parameter_object.step2.Period(MARCH_10, MARCH_12);
        assertEquals(statistics.revenue("S1", period, "PLN"), statistics.revenue("S1", MARCH_10, MARCH_12, "PLN"));
        assertEquals(statistics.refunds("S1", period, "PLN"), statistics.refunds("S1", MARCH_10, MARCH_12, "PLN"));
        assertEquals(statistics.averageDailyRevenue("S1", period, "PLN"),
                statistics.averageDailyRevenue("S1", MARCH_10, MARCH_12, "PLN"));
    }
}

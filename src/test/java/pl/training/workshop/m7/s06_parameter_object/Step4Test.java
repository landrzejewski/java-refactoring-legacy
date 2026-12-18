package pl.training.workshop.m7.s06_parameter_object;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m7/s06 step4")
final class Step4Test extends SalesStatisticsContractTest {
    @Override
    protected SalesPanel panel(List<Sale> ledger) {
        return new pl.training.workshop.m7.s06_parameter_object.step4.SalesDashboard(new pl.training.workshop.m7.s06_parameter_object.step4.SalesStatistics(ledger));
    }

    @Test
    @DisplayName("Period: okres jednodniowy ma days() == 1")
    void oneDayPeriodHasOneDay() {
        assertEquals(1, new pl.training.workshop.m7.s06_parameter_object.step4.Period(MARCH_11, MARCH_11).days());
    }

    @Test
    @DisplayName("Period jest obiektem wartości: równość po zawartości")
    void periodsAreEqualByValue() {
        assertEquals(new pl.training.workshop.m7.s06_parameter_object.step4.Period(MARCH_10, MARCH_12), new pl.training.workshop.m7.s06_parameter_object.step4.Period(LocalDate.parse("2026-03-10"), MARCH_12));
    }
}

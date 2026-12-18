package pl.training.workshop.m7.s06_parameter_object;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m7/s06 step5")
final class Step5Test extends SalesStatisticsContractTest {
    @Override
    protected SalesPanel panel(List<Sale> ledger) {
        return new pl.training.workshop.m7.s06_parameter_object.step5.SalesDashboard(new pl.training.workshop.m7.s06_parameter_object.step5.SalesStatistics(ledger));
    }

    @Override
    protected boolean validatesPeriod() {
        return true;
    }

    @Test
    @DisplayName("Period: okres jednodniowy ma days() == 1")
    void oneDayPeriodHasOneDay() {
        assertEquals(1, new pl.training.workshop.m7.s06_parameter_object.step5.Period(MARCH_11, MARCH_11).days());
    }

    @Test
    @DisplayName("Period jest obiektem wartości: równość po zawartości")
    void periodsAreEqualByValue() {
        assertEquals(new pl.training.workshop.m7.s06_parameter_object.step5.Period(MARCH_10, MARCH_12), new pl.training.workshop.m7.s06_parameter_object.step5.Period(LocalDate.parse("2026-03-10"), MARCH_12));
    }

    /** Nowy moment zgłoszenia błędu: przy tworzeniu okresu, zanim ktokolwiek policzy statystyki. */
    @Test
    @DisplayName("odwróconego okresu nie da się utworzyć")
    void reversedPeriodCannotBeCreated() {
        var error = assertThrows(IllegalArgumentException.class, () -> new pl.training.workshop.m7.s06_parameter_object.step5.Period(MARCH_12, MARCH_10));
        assertEquals("from is after to", error.getMessage());
    }
}

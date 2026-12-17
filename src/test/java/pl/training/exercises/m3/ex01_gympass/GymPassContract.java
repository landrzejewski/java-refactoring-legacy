package pl.training.exercises.m3.ex01_gympass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Zachowanie recepcji siłowni. Te same testy uruchamia {@link GymPassTest} na kodzie startowym i na rozwiązaniu.
 * Testy korzystają tylko z kontraktu: {@link PassDesk}, {@link PassType} i {@link Quote}.
 */
abstract class GymPassContract {

    protected abstract PassDesk desk();

    @ParameterizedTest(name = "{0}, {1} mies., student={2} -> {3}")
    @CsvSource({
            "OPEN,      1,  false, 149.90",
            "OFF_PEAK,  1,  false, 99.90",
            "WEEKEND,   1,  false, 79.90",
            "WEEKEND,   3,  false, 239.70",
            "OPEN,      5,  false, 749.50",
            "OPEN,      6,  false, 854.43",
            "OPEN,      11, false, 1566.46",
            "OPEN,      12, false, 1528.98",
            "OPEN,      24, false, 3057.96",
            "OFF_PEAK,  1,  true,  79.92",
            "WEEKEND,   7,  true,  425.07",
            "OFF_PEAK,  12, true,  815.18"})
    void saleAndRenewalCostTheSame(PassType type, int months, boolean student, String expected) {
        assertAmount(expected, desk().sell(type, months, student).passPrice());
        assertAmount(expected, desk().renew(type, months, student, 0).passPrice());
    }

    @Test
    void priceIsRoundedHalfUpOnce() {
        // 11 x 149.90 = 1648.90, po 5% rabatu 1566.455
        assertAmount("1566.46", desk().sell(PassType.OPEN, 11, false).passPrice());
    }

    @ParameterizedTest(name = "sprzedaż na {0} mies. -> wpisowe {1}")
    @CsvSource({"1, 49.00", "11, 49.00", "12, 0.00", "24, 0.00"})
    void joiningFeeIsWaivedFromTwelveMonths(int months, String expectedFee) {
        assertAmount(expectedFee, desk().sell(PassType.OPEN, months, false).fee());
    }

    @ParameterizedTest(name = "przedłużenie {0} dni po wygaśnięciu -> opłata {1}")
    @CsvSource({"0, 0.00", "30, 0.00", "31, 49.00", "90, 49.00"})
    void lateRenewalFeeAfterThirtyDays(int daysAfterExpiry, String expectedFee) {
        assertAmount(expectedFee, desk().renew(PassType.OPEN, 3, false, daysAfterExpiry).fee());
    }

    @Test
    void lateRenewalFeeIsNotWaivedForYearlyPass() {
        assertAmount("49.00", desk().renew(PassType.OPEN, 12, false, 45).fee());
    }

    @Test
    void renewalOnTimeHasNoJoiningFee() {
        assertAmount("0.00", desk().renew(PassType.WEEKEND, 1, false, 0).fee());
    }

    @Test
    void totalIsPricePlusFee() {
        assertAmount("198.90", desk().sell(PassType.OPEN, 1, false).total());
        assertAmount("1577.98", desk().renew(PassType.OPEN, 12, false, 31).total());
    }

    @ParameterizedTest(name = "okres {0} mies. jest odrzucany")
    @ValueSource(ints = {-1, 0, 25})
    void periodOutsideOneToTwentyFourMonthsIsRejected(int months) {
        assertThrows(IllegalArgumentException.class, () -> desk().sell(PassType.OPEN, months, false));
        assertThrows(IllegalArgumentException.class, () -> desk().renew(PassType.OPEN, months, false, 0));
    }

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> "oczekiwano " + expected + ", jest " + actual);
    }
}

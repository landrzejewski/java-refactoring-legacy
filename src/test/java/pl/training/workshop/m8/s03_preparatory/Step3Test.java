package pl.training.workshop.m8.s03_preparatory;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Clock;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Commit 3 to nowa funkcja: wspólny zestaw musi nadal przechodzić, a nowa reguła ma własne testy granic
 * czasu. Daty są czasem lokalnym Warszawy - zegar ma strefę Europe/Warsaw, a 00:00 w Warszawie to jeszcze
 * poprzedni dzień w UTC.
 */
@DisplayName("m8/s03 step3")
final class Step3Test extends PreparatoryContractTest {
    @Override
    protected Pricing pricing(Clock clock) {
        return pl.training.workshop.m8.s03_preparatory.step3.CheckoutPricing.create(clock);
    }

    private static final Cart HUNDRED = cart(null, "100.00");

    @Test
    @DisplayName("Black Friday 2026 (27.11) od 00:00 do 23:59 czasu polskiego: -10%")
    void blackFridayWholeDay() {
        assertEquals(new BigDecimal("90.00"), total("2026-11-27T00:00", HUNDRED));
        assertEquals(new BigDecimal("90.00"), total("2026-11-27T23:59", HUNDRED));
    }

    @Test
    @DisplayName("dzień przed i dzień po Black Friday: bez rabatu (00:00 28.11 w Warszawie to jeszcze 27.11 w UTC)")
    void dayBeforeAndAfter() {
        assertEquals(new BigDecimal("100.00"), total("2026-11-26T23:59", HUNDRED));
        assertEquals(new BigDecimal("100.00"), total("2026-11-28T00:00", HUNDRED));
    }

    @Test
    @DisplayName("Black Friday to dzień po czwartym czwartku listopada także w innych latach (2027: 26.11; 2024: 29.11, piąty piątek)")
    void dayAfterFourthThursdayInOtherYears() {
        assertEquals(new BigDecimal("90.00"), total("2027-11-26T12:00", HUNDRED));
        assertEquals(new BigDecimal("100.00"), total("2027-11-19T12:00", HUNDRED));
        assertEquals(new BigDecimal("90.00"), total("2024-11-29T12:00", HUNDRED));
        assertEquals(new BigDecimal("100.00"), total("2024-11-22T12:00", HUNDRED));
    }

    @Test
    @DisplayName("Black Friday po kuponie, przed rabatem kwotowym: 400 -> 360 -> 324 -> 304")
    void blackFridayOrderAmongRules() {
        assertEquals(new BigDecimal("304.00"), total("2026-11-27T12:00", cart("WELCOME10", "400.00")));
    }
}

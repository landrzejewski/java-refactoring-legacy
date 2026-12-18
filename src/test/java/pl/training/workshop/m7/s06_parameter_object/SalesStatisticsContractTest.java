package pl.training.workshop.m7.s06_parameter_object;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Wyniki statystyk przed wprowadzeniem obiektu parametrów, sprawdzane przez panel ({@link SalesPanel}),
 * czyli przez API, które nie zmienia się w żadnym kroku. Sygnatury {@code SalesStatistics} się zmieniają,
 * więc testy, które ich dotykają bezpośrednio, są tylko w podklasach kroków.
 *
 * <p>Jedyna zmiana zachowania (krok 5): odwrócone daty w średniej dziennej. Do kroku 4 przypięty jest obecny
 * wynik 0.00, od kroku 5 wyjątek przy tworzeniu okresu (hook {@link #validatesPeriod()}).
 */
abstract class SalesStatisticsContractTest {
    protected static final LocalDate MARCH_10 = LocalDate.of(2026, 3, 10);
    protected static final LocalDate MARCH_11 = LocalDate.of(2026, 3, 11);
    protected static final LocalDate MARCH_12 = LocalDate.of(2026, 3, 12);

    protected static final List<Sale> LEDGER = List.of(
            sale("S1", "2026-03-09", SaleKind.SALE, "100.00", "PLN"),   // przed okresem
            sale("S1", "2026-03-10", SaleKind.SALE, "200.00", "PLN"),
            sale("S1", "2026-03-11", SaleKind.SALE, "50.50", "PLN"),
            sale("S1", "2026-03-11", SaleKind.REFUND, "20.00", "PLN"),
            sale("S1", "2026-03-12", SaleKind.SALE, "30.00", "EUR"),    // inna waluta
            sale("S2", "2026-03-10", SaleKind.SALE, "999.00", "PLN"),   // inny sklep
            sale("S1", "2026-03-13", SaleKind.SALE, "10.00", "PLN"));   // po okresie

    /** Hook wariantu: panel złożony ze statystyk danego kroku. */
    protected abstract SalesPanel panel(List<Sale> ledger);

    /** Hook zmiany kontraktu: od kroku 5 {@code new Period(from, to)} odrzuca odwrócone daty. */
    protected boolean validatesPeriod() {
        return false;
    }

    private static Sale sale(String shop, String day, SaleKind kind, String amount, String currency) {
        return new Sale(shop, LocalDate.parse(day), kind, new BigDecimal(amount), currency);
    }

    @Test
    @DisplayName("podsumowanie: tylko sklep, waluta i okres z formularza, oba końce okresu włącznie")
    void summaryForThreeDays() {
        assertEquals("Sklep S1, 2026-03-10..2026-03-12: przychod 250.50 PLN, zwroty 20.00 PLN, srednio dziennie 83.50 PLN",
                panel(LEDGER).summary("S1", MARCH_10, MARCH_12, "PLN"));
    }

    /** Łapie {@code contains} z {@code isAfter/isBefore}, które wyklucza końce okresu. */
    @Test
    @DisplayName("okres jednodniowy: dzień 10 marca należy do okresu 10-10 marca")
    void oneDayPeriodIncludesItsDay() {
        assertEquals("Sklep S1, 2026-03-10..2026-03-10: przychod 200.00 PLN, zwroty 0.00 PLN, srednio dziennie 200.00 PLN",
                panel(LEDGER).summary("S1", MARCH_10, MARCH_10, "PLN"));
    }

    /** Łapie {@code days()} bez „+ 1”: okres jednodniowy dałby dzielenie przez zero. */
    @Test
    @DisplayName("okres jednodniowy ma jeden dzień: średnia równa przychodowi dnia")
    void oneDayAverage() {
        assertEquals("srednio dziennie 50.50 PLN", panel(LEDGER).dailyAverage("S1", MARCH_11, MARCH_11, "PLN"));
    }

    @Test
    @DisplayName("inna waluta liczona osobno")
    void otherCurrency() {
        assertEquals("srednio dziennie 10.00 EUR", panel(LEDGER).dailyAverage("S1", MARCH_10, MARCH_12, "EUR"));
    }

    @Test
    @DisplayName("podsumowanie z odwróconymi datami: ten sam błąd w każdym kroku")
    void summaryRejectsReversedDates() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> panel(LEDGER).summary("S1", MARCH_12, MARCH_10, "PLN"));
        assertEquals("from is after to", error.getMessage());
    }

    /**
     * Średnia dzienna nigdy nie sprawdzała dat. Do kroku 4 przypinamy obecny wynik (0.00 dla ujemnej liczby dni),
     * od kroku 5 wyjątek przy tworzeniu okresu. Łapie walidację „przemyconą” wcześniej, np. w kroku 1.
     */
    @Test
    @DisplayName("odwrócone daty w średniej: 0.00 do kroku 4, wyjątek od kroku 5 (zmiana kontraktu)")
    void reversedDatesInAverage() {
        if (validatesPeriod()) {
            assertThrows(IllegalArgumentException.class,
                    () -> panel(LEDGER).dailyAverage("S1", MARCH_12, MARCH_10, "PLN"));
        } else {
            assertEquals("srednio dziennie 0.00 PLN", panel(LEDGER).dailyAverage("S1", MARCH_12, MARCH_10, "PLN"));
        }
    }
}

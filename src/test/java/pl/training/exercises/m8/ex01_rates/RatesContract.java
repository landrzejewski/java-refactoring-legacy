package pl.training.exercises.m8.ex01_rates;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Zachowanie kantoru, niezależne od dostawcy kursów. Te same testy uruchamia {@link RatesTest} na kodzie startowym,
 * na rozwiązaniu oraz na obu implementacjach stojących za przełącznikiem: wynik ma być identyczny.
 * Testy korzystają tylko z kontraktu: {@link CurrencyDesk}.
 */
abstract class RatesContract {

    protected abstract CurrencyDesk desk();

    private BigDecimal convert(String amount, String from, String to) {
        return desk().convert(new BigDecimal(amount), from, to);
    }

    @ParameterizedTest(name = "{0} {1} -> {3} {2}")
    @CsvSource({
            "100,    EUR, PLN, 429.50",
            "100,    PLN, USD, 25.08",
            "250,    GBP, CHF, 274.72",
            "5000,   HUF, EUR, 12.71",
            "1000,   USD, JPY, 149046.73"})
    void convertsThroughPlnRates(String amount, String from, String to, String expected) {
        assertEquals(new BigDecimal(expected), convert(amount, from, to));
    }

    @Test
    void rateQuotedPerHundredUnitsIsDividedByUnits() {
        assertEquals(new BigDecimal("267.50"), convert("10000", "JPY", "PLN"));
        assertEquals(new BigDecimal("109.15"), convert("10000", "HUF", "PLN"));
    }

    @Test
    void resultIsRoundedHalfUpToGrosz() {
        assertEquals(new BigDecimal("1.61"), convert("60", "JPY", "PLN"));
    }

    @Test
    void sameCurrencyOnlyRoundsAmount() {
        assertEquals(new BigDecimal("10.01"), convert("10.005", "PLN", "PLN"));
        assertEquals(new BigDecimal("7.00"), convert("7", "EUR", "EUR"));
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "XYZ, PLN",
            "PLN, XYZ",
            "EUR, XYZ"})
    void unknownCurrencyIsRejected(String from, String to) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> convert("10", from, to));
        assertEquals("Nieznana waluta: XYZ", error.getMessage());
    }

    @ParameterizedTest(name = "{0}/{1} -> {2}")
    @CsvSource(delimiter = '|', value = {
            "EUR | PLN | 1 EUR = 4.2950 PLN",
            "PLN | EUR | 1 PLN = 0.2328 EUR",
            "EUR | USD | 1 EUR = 1.0773 USD",
            "USD | JPY | 1 USD = 149.0467 JPY",
            "JPY | PLN | 1 JPY = 0.0268 PLN",
            "HUF | PLN | 1 HUF = 0.0109 PLN"})
    void quotesCrossRateWithFourDecimals(String from, String to, String expected) {
        assertEquals(expected, desk().quote(from, to));
    }

    @Test
    void quoteOfUnknownCurrencyIsRejected() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> desk().quote("EUR", "BTC"));
        assertEquals("Nieznana waluta: BTC", error.getMessage());
    }

    @Test
    void boardListsRatesPerUnitSortedByCode() {
        assertEquals("""
                Kursy srednie z dnia 2026-03-02 (PLN za 1 jednostke)
                CHF 4.5612
                EUR 4.2950
                GBP 5.0123
                HUF 0.0109
                JPY 0.0268
                USD 3.9870
                """, desk().board());
    }
}

package pl.training.exercises.m6.ex06_shipping_quote_decorator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Wycena przesyłki dla wszystkich ośmiu kombinacji usług (paczka o wartości 500.00). Wspólne dla start
 * (Twój kod) i solution. Kolejność naliczania: kurier 14.99, ubezpieczenie 1% wartości paczki, pobranie
 * 2% sumy do tej chwili, sobota +12.00.
 */
abstract class QuotesContractTest {
    private static final BigDecimal VALUE = new BigDecimal("500.00");

    protected abstract Quotes newQuotes();

    @ParameterizedTest(name = "ubezpieczenie={0}, pobranie={1}, sobota={2}: {3}, {4}")
    @CsvSource(delimiter = '|', textBlock = """
            false | false | false | 14.99 | Kurier
            true  | false | false | 19.99 | Kurier + ubezpieczenie
            false | true  | false | 15.29 | Kurier + pobranie
            false | false | true  | 26.99 | Kurier + sobota
            true  | true  | false | 20.39 | Kurier + ubezpieczenie + pobranie
            true  | false | true  | 31.99 | Kurier + ubezpieczenie + sobota
            false | true  | true  | 27.29 | Kurier + pobranie + sobota
            true  | true  | true  | 32.39 | Kurier + ubezpieczenie + pobranie + sobota
            """)
    @DisplayName("osiem kombinacji usług")
    void allCombinations(boolean insurance, boolean cod, boolean saturday, String price, String summary) {
        QuoteRequest request = new QuoteRequest(VALUE, insurance, cod, saturday);
        assertEquals(new BigDecimal(price), newQuotes().price(request));
        assertEquals(summary, newQuotes().summary(request));
    }

    /** Łapie pobranie opakowane na zewnątrz soboty: 2% liczone wtedy od 26.99 daje 27.53. */
    @Test
    @DisplayName("pobranie liczy 2% bez opłaty za sobotę")
    void cashOnDeliveryExcludesSaturdayFee() {
        assertEquals(new BigDecimal("27.29"), newQuotes().price(new QuoteRequest(VALUE, false, true, true)));
    }

    /** Łapie drukarkę, która rozpoznaje pobranie po klasie obiektu ({@code instanceof CashOnDelivery}). */
    @Test
    @DisplayName("etykieta z pobraniem także wtedy, gdy przesyłka idzie w sobotę")
    void labelShowsCashOnDeliveryUnderSaturday() {
        assertEquals("KURIER | POBRANIE", newQuotes().label(new QuoteRequest(VALUE, true, true, true)));
        assertEquals("KURIER | OPŁACONA", newQuotes().label(new QuoteRequest(VALUE, true, false, true)));
    }
}

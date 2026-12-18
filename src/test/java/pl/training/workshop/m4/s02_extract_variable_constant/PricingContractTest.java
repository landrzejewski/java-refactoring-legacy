package pl.training.workshop.m4.s02_extract_variable_constant;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Wycena zapisana przed wyodrębnianiem zmiennych i stałych (slajdy 4.2). Kwoty porównujemy przez
 * {@code equals}, więc liczy się też skala {@code BigDecimal}.
 */
abstract class PricingContractTest {
    private static final BigDecimal ITEM_PRICE = new BigDecimal("2.00");

    private int numbersUsed;
    private final QuoteNumbers numbers = () -> 100 + ++numbersUsed;

    /** Hook wariantu: wycena z danego kroku. */
    protected abstract Pricing newPricer(QuoteNumbers numbers);

    private Quote quote(int quantity, String country, Customer customer) {
        return newPricer(numbers).quote(new OrderRequest(quantity, ITEM_PRICE, country), customer);
    }

    /**
     * Granice formuły: rabat ilościowy od 501. sztuki, dostawa 10% ceny bazowej z limitem 100 zł
     * (osiągniętym dokładnie przy 500 sztukach). Kraj spoza listy VAT, klient bez punktów.
     */
    @ParameterizedTest(name = "{0} szt. po 2.00 -> netto {1}")
    @CsvSource({
            "100,  220.00",
            "500,  1100.00",
            "501,  1101.90",
            "2000, 3950.00"})
    @DisplayName("cena netto: baza - rabat ilościowy + dostawa z limitem")
    void netPriceFollowsFormula(int quantity, String expectedNet) {
        assertEquals(new BigDecimal(expectedNet), quote(quantity, "US", new Customer("Ewa Lis", 0)).net());
    }

    @Test
    @DisplayName("stały klient (ponad 1000 pkt) dostaje 2% od ceny netto")
    void loyalCustomerGetsTwoPercent() {
        assertEquals(new BigDecimal("215.60"), quote(100, "US", new Customer("Anna Nowak", 1001)).net());
    }

    @Test
    @DisplayName("dokładnie 1000 punktów to jeszcze nie stały klient")
    void thousandPointsIsNotLoyal() {
        assertEquals(new BigDecimal("220.00"), quote(100, "US", new Customer("Jan Kowalski", 1000)).net());
    }

    /**
     * Łapie wyodrębnienie {@code int points = customer.loyaltyPoints()} przed warunkiem: odczyt następuje
     * wtedy przed sprawdzeniem {@code null} i gość dostaje {@code NullPointerException}.
     */
    @Test
    @DisplayName("gość (customer == null) dostaje wycenę bez NPE")
    void guestDoesNotThrow() {
        Quote quote = assertDoesNotThrow(() -> quote(100, "US", null));
        assertEquals(new BigDecimal("220.00"), quote.net());
        assertEquals("Wycena Q-101 dla gościa", quote.label());
    }

    @Test
    @DisplayName("kraj z listy VAT: stawka 23% doliczona do netto")
    void vatIsAddedForEuCountry() {
        Quote quote = quote(500, "PL", new Customer("Ewa Lis", 0));
        assertEquals(new BigDecimal("1100.00"), quote.net());
        assertEquals(new BigDecimal("253.00"), quote.vat());
        assertEquals(new BigDecimal("1353.00"), quote.gross());
    }

    @Test
    @DisplayName("kraj spoza listy: VAT 0.00, brutto równe netto")
    void noVatOutsideEu() {
        Quote quote = quote(100, "US", new Customer("Ewa Lis", 0));
        assertEquals(new BigDecimal("0.00"), quote.vat());
        assertEquals(quote.net(), quote.gross());
    }

    /**
     * Łapie zamianę zmiennej {@code number} na zapytanie (Replace Temp with Query) albo jej wklejenie:
     * każde użycie wołałoby wtedy {@code numbers.next()} i zużywało nowy numer.
     */
    @Test
    @DisplayName("jedna wycena zużywa dokładnie jeden numer, a etykieta ma ten sam numer co wycena")
    void quoteNumberIsDrawnOnce() {
        Quote quote = quote(100, "PL", new Customer("Anna Nowak", 0));
        assertEquals(1, numbersUsed);
        assertEquals("Q-101", quote.number());
        assertEquals("Wycena Q-101 dla Anna Nowak", quote.label());
    }
}

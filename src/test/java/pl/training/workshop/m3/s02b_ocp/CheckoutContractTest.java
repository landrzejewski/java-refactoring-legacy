package pl.training.workshop.m3.s02b_ocp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt sceny m3/s02b. Lista obsługiwanych metod płatności to hook {@link #methods()}: krok 4 dodaje
 * {@code mobile} (nowa funkcja, nie refaktoryzacja).
 */
abstract class CheckoutContractTest {
    private static final Currency PLN = Currency.getInstance("PLN");
    private static final Currency EUR = Currency.getInstance("EUR");

    protected abstract Checkout checkout();

    /** Hook: metody płatności obsługiwane przez wariant. */
    protected List<String> methods() {
        return List.of("card", "transfer");
    }

    @Test
    @DisplayName("karta: opłata 1.5%, waluty PLN/EUR/USD, referencja CARD-")
    void card() {
        assertEquals(new BigDecimal("3.00"), checkout().fee("card", new BigDecimal("200.00")));
        assertTrue(checkout().supports("card", EUR));
        assertEquals(new Receipt("Z1", "CARD-Z1", new BigDecimal("203.00")),
                checkout().pay("card", "Z1", new BigDecimal("200.00"), EUR));
    }

    @Test
    @DisplayName("przelew: opłata 1.00 zł, tylko PLN, referencja TR/")
    void transfer() {
        assertEquals(new BigDecimal("1.00"), checkout().fee("transfer", new BigDecimal("200.00")));
        assertFalse(checkout().supports("transfer", EUR));
        assertEquals(new Receipt("Z2", "TR/Z2", new BigDecimal("201.00")),
                checkout().pay("transfer", "Z2", new BigDecimal("200.00"), PLN));
    }

    @Test
    @DisplayName("płatność w nieobsługiwanej walucie: komunikat z nazwą metody i waluty")
    void unsupportedCurrency() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> checkout().pay("transfer", "Z3", BigDecimal.TEN, EUR));
        assertEquals("transfer does not support EUR", error.getMessage());
    }

    @Test
    @DisplayName("nieznana metoda: ten sam komunikat w każdej operacji")
    void unknownMethodInEveryOperation() {
        for (Runnable operation : List.<Runnable>of(
                () -> checkout().fee("blik", BigDecimal.TEN),
                () -> checkout().supports("blik", PLN),
                () -> checkout().pay("blik", "Z4", BigDecimal.TEN, PLN))) {
            var error = assertThrows(IllegalArgumentException.class, operation::run);
            assertEquals("unknown payment method: blik", error.getMessage());
        }
    }

    /**
     * Pułapka ze slajdu: przy wiedzy rozproszonej w switchach nowa metoda dopisana do dwóch z trzech
     * instrukcji kompiluje się, a pominięta wychodzi dopiero w czasie działania. Ten test przechodzi przez
     * WSZYSTKIE operacje dla KAŻDEJ metody z hooka - łapie każdy pominięty switch.
     */
    @Test
    @DisplayName("każda metoda płatności obsługuje wszystkie operacje w PLN")
    void everyMethodSupportsEveryOperation() {
        for (String method : methods()) {
            BigDecimal fee = checkout().fee(method, new BigDecimal("100.00"));
            assertTrue(checkout().supports(method, PLN), method);
            Receipt receipt = checkout().pay(method, "Z5", new BigDecimal("100.00"), PLN);
            assertEquals(new BigDecimal("100.00").add(fee), receipt.charged(), method);
        }
    }
}

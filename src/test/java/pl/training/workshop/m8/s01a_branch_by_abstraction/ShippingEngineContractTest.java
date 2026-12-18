package pl.training.workshop.m8.s01a_branch_by_abstraction;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

/**
 * Kontrakt gałęzi w kodzie (slajd 8.1, „Przebieg i ograniczenia gałęzi w kodzie”).
 *
 * <p>Każdy przypadek ma dwa oczekiwane koszty dostawy: według starego cennika (LEGACY) i według nowego
 * (RULES). Helper {@link #assertShipping} wycenia koszyk trzy razy: bez klucza {@code shipping.engine}
 * (konfiguracja domyślna), z {@code LEGACY} i z {@code RULES}. Który cennik obowiązuje w danym ustawieniu,
 * mówi hook {@link #engineFor(String)} - to jedyne miejsce, w którym warianty się różnią:
 *
 * <pre>
 * | wariant     | brak klucza | LEGACY | RULES  |
 * | start/step1 | LEGACY      | LEGACY | LEGACY |   (konfiguracja jeszcze nieczytana)
 * | step2       | LEGACY      | LEGACY | RULES  |   (wdrożone, niewydane)
 * | step3       | RULES       | LEGACY | RULES  |   (wydane, okno wycofania otwarte)
 * | step4       | RULES       | RULES  | RULES  |   (stara ścieżka usunięta)
 * </pre>
 *
 * <p>Przypadki graniczne (próg darmowej dostawy {@code >= 200}, wagi 1000/1001 g i 5000/5001 g,
 * zaokrąglenie {@code double}) łapią „poprawki przy okazji” w trakcie przenoszenia starego kodu.
 */
abstract class ShippingEngineContractTest {

    /** Cennik, który ma obowiązywać w danej konfiguracji. */
    protected enum Engine { LEGACY, RULES }

    /** Hook wariantu: punkt wejścia {@code new CheckoutService(config)}. */
    protected abstract Checkout checkout(Properties config);

    /** Hook wariantu: cennik dla wartości klucza {@code shipping.engine} ({@code null} = brak klucza). */
    protected abstract Engine engineFor(String setting);

    /** Hook wariantu: pakiet wariantu, do testów czytających źródła. */
    protected abstract String variantPackage();

    /** Hook wariantu: czy istnieje już abstrakcja {@code ShippingFeeCalculator} (od step1). */
    protected abstract boolean hasAbstraction();

    private static CartLine line(String sku, int quantity, String unitPrice, int weightGrams) {
        return new CartLine(sku, quantity, new BigDecimal(unitPrice), weightGrams);
    }

    private static Cart cart(boolean express, CartLine... lines) {
        return new Cart(List.of(lines), express);
    }

    private void assertShipping(Cart cart, String legacyFee, String rulesFee) {
        assertAll(Arrays.stream(new String[] {null, "LEGACY", "RULES"}).map(setting -> () -> {
            Properties config = new Properties();
            if (setting != null) {
                config.setProperty("shipping.engine", setting);
            }
            Quote quote = checkout(config).quote(cart);
            String expected = engineFor(setting) == Engine.LEGACY ? legacyFee : rulesFee;
            assertEquals(new BigDecimal(expected), quote.shipping(), "shipping.engine=" + setting);
            assertEquals(quote.items().add(quote.shipping()), quote.total(), "suma dla shipping.engine=" + setting);
        }));
    }

    @Nested
    @DisplayName("koszt dostawy według wagi")
    class ByWeight {
        @Test
        @DisplayName("lekka paczka: LEGACY 9.99, RULES 11.99")
        void lightParcel() {
            assertShipping(cart(false, line("BOOK-1", 1, "89.00", 800)), "9.99", "11.99");
        }

        @Test
        @DisplayName("granica 1 kg: 1000 g to jeszcze najniższy próg starego cennika, 1001 g już nie")
        void oneKilogramBoundary() {
            assertShipping(cart(false, line("MUG-1", 2, "24.50", 500)), "9.99", "11.99");
            assertShipping(cart(false, line("MUG-1", 1, "24.50", 1001)), "14.99", "11.99");
        }

        @Test
        @DisplayName("granica 5 kg: 5001 g dolicza 2.50 za rozpoczęty kilogram w starym cenniku")
        void fiveKilogramBoundary() {
            assertShipping(cart(false, line("BOOK-1", 1, "89.00", 5000)), "14.99", "16.99");
            assertShipping(cart(false, line("BOOK-1", 1, "89.00", 5001)), "17.49", "16.99");
        }

        @Test
        @DisplayName("ciężka paczka 12,5 kg: LEGACY 34.99, RULES 25.99")
        void heavyParcel() {
            assertShipping(cart(false, line("DESK-1", 1, "100.00", 12_500)), "34.99", "25.99");
        }
    }

    @Nested
    @DisplayName("darmowa dostawa i ekspres")
    class ThresholdsAndExpress {
        @Test
        @DisplayName("stary próg darmowej dostawy to 200.00 włącznie (>=), 199.99 płaci")
        void freeShippingBoundary() {
            assertShipping(cart(false, line("PHONE-CASE", 2, "100.00", 750)), "0.00", "11.99");
            assertShipping(cart(false, line("PHONE-CASE", 1, "199.99", 1500)), "14.99", "11.99");
        }

        @Test
        @DisplayName("nowy próg darmowej dostawy to 250.00")
        void newFreeShippingThreshold() {
            assertShipping(cart(false, line("BOOK-1", 2, "125.00", 800)), "0.00", "0.00");
        }

        @Test
        @DisplayName("ekspres dolicza się do opłaty za wagę (29.89 w starym cenniku po zaokrągleniu double)")
        void expressAddsSurcharge() {
            assertShipping(cart(true, line("BOOK-1", 1, "89.00", 800)), "29.89", "36.89");
        }

        @Test
        @DisplayName("ekspres płaci się także przy darmowej dostawie")
        void expressWithFreeShipping() {
            assertShipping(cart(true, line("BOOK-1", 2, "125.00", 800)), "19.90", "24.90");
        }
    }

    @Test
    @DisplayName("abstrakcja jest zapisana w typach docelowych: ani interfejs, ani jego parametr nie używają double")
    void abstractionUsesTargetTypes() {
        assumeTrue(hasAbstraction(), "abstrakcja pojawia się w step1");
        Path dir = Sources.dirOf(variantPackage());
        String calculator = withoutComments(Sources.read(dir.resolve("ShippingFeeCalculator.java")));
        String shipment = withoutComments(Sources.read(dir.resolve("Shipment.java")));
        assertTrue(calculator.contains("BigDecimal feeFor(Shipment"), calculator);
        assertFalse(calculator.contains("double") || shipment.contains("double"),
                "interfejs w typach starego kodu przeniósłby jego problemy do nowej implementacji");
    }

    /** Sam kod, bez komentarzy: Javadoc może wspominać o {@code double}, sygnatura nie. */
    private static String withoutComments(String source) {
        return source.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\n]*", "");
    }

    /** Pliki źródłowe wariantu, np. do sprawdzenia, czy zniknęły elementy przejściowe. */
    protected List<String> variantSources() {
        return Sources.javaFiles(variantPackage()).stream().map(Sources::read).toList();
    }

    protected boolean variantHasFile(String name) {
        return Files.exists(Sources.dirOf(variantPackage()).resolve(name));
    }
}

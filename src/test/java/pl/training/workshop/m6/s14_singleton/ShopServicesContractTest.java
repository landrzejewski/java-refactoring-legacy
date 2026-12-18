package pl.training.workshop.m6.s14_singleton;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Zachowanie sklepu zapisane PRZED usunięciem Singletona. Każdy wariant (start, step1...) przechodzi te same testy.
 *
 * <p>Globalny stan: w start i krokach 1-2 wszystkie sklepy dzielą jeden {@code TaxRegistry.getInstance()}.
 * Test, który przeładuje stawki, zmieniłby wynik następnych testów. Dlatego {@code @BeforeEach} i {@code @AfterEach}
 * przywracają domyślne stawki przez panel administratora. Od kroku 3 to sprzątanie jest zbędne - i o to chodzi.
 */
abstract class ShopServicesContractTest {
    static final Map<String, BigDecimal> DEFAULT_RATES = Map.of(
            "BOOK", new BigDecimal("0.05"),
            "FOOD", new BigDecimal("0.08"),
            "ELECTRONICS", new BigDecimal("0.23"));

    static final Map<String, BigDecimal> NEW_RATES = Map.of(
            "BOOK", new BigDecimal("0.08"),
            "FOOD", new BigDecimal("0.05"),
            "ELECTRONICS", new BigDecimal("0.23"));

    /** Hook wariantu: złożony sklep danego kroku. */
    protected abstract ShopServices newShop();

    /** Hook wariantu: {@code PriceCalculator} ze stawkami z testu albo {@code null}, gdy wariant nie ma takiego konstruktora. */
    protected GrossPrices priceCalculatorWith(TaxRates rates) {
        return null;
    }

    /** Hook wariantu: czy wszystkie sklepy dzielą jeden globalny rejestr (start i kroki 1-2). */
    protected boolean sharesGlobalRegistry() {
        return true;
    }

    @BeforeEach
    @AfterEach
    void restoreGlobalRates() {
        newShop().reloadRates(DEFAULT_RATES);
    }

    private static BigDecimal amount(String value) {
        return new BigDecimal(value);
    }

    @Nested
    @DisplayName("stawki domyślne")
    class DefaultRates {
        @Test
        @DisplayName("cena brutto według kategorii, zaokrąglona HALF_UP do groszy")
        void grossPriceByCategory() {
            ShopServices shop = newShop();
            assertEquals(amount("93.45"), shop.grossPrice("BOOK", amount("89.00")));
            assertEquals(amount("26.46"), shop.grossPrice("FOOD", amount("24.50")));
            assertEquals(amount("1598.99"), shop.grossPrice("ELECTRONICS", amount("1299.99")));
        }

        @Test
        @DisplayName("linia faktury: netto, stawka, VAT i brutto")
        void invoiceLine() {
            assertEquals("BOOK-1 net 89.00 VAT 5% 4.45 gross 93.45",
                    newShop().invoiceLine("BOOK-1", "BOOK", amount("89.00")));
        }

        @Test
        @DisplayName("nieznana kategoria: IllegalArgumentException z nazwą kategorii, w obu serwisach")
        void unknownCategoryIsRejected() {
            ShopServices shop = newShop();
            var price = assertThrows(IllegalArgumentException.class, () -> shop.grossPrice("TOYS", amount("10.00")));
            assertEquals("unknown tax category: TOYS", price.getMessage());
            var invoice = assertThrows(IllegalArgumentException.class, () -> shop.invoiceLine("T-1", "TOYS", amount("10.00")));
            assertEquals("unknown tax category: TOYS", invoice.getMessage());
        }
    }

    @Nested
    @DisplayName("przeładowanie stawek z panelu administratora")
    class Reload {
        /** Łapie: stary konstruktor przekazujący niezmienną kopię stawek zamiast żywego rejestru. */
        @Test
        @DisplayName("PriceCalculator widzi nowe stawki od razu, bez tworzenia nowego obiektu")
        void priceCalculatorSeesReloadedRates() {
            ShopServices shop = newShop();
            assertEquals(amount("93.45"), shop.grossPrice("BOOK", amount("89.00")));
            shop.reloadRates(NEW_RATES);
            assertEquals(amount("96.12"), shop.grossPrice("BOOK", amount("89.00")));
        }

        /** Łapie: to samo dla InvoiceService - każda klasa przełączana osobno, każda może dostać migawkę. */
        @Test
        @DisplayName("InvoiceService widzi nowe stawki od razu")
        void invoiceServiceSeesReloadedRates() {
            ShopServices shop = newShop();
            shop.invoiceLine("BOOK-1", "BOOK", amount("89.00"));
            shop.reloadRates(NEW_RATES);
            assertEquals("BOOK-1 net 89.00 VAT 8% 7.12 gross 96.12", shop.invoiceLine("BOOK-1", "BOOK", amount("89.00")));
        }

        /** Łapie: korzeń kompozycji tworzący osobny rejestr dla panelu i osobny dla serwisów. */
        @Test
        @DisplayName("oba serwisy i panel dzielą jeden rejestr: po przeładowaniu cena i faktura się zgadzają")
        void servicesShareOneRegistry() {
            ShopServices shop = newShop();
            shop.reloadRates(NEW_RATES);
            assertEquals(amount("25.73"), shop.grossPrice("FOOD", amount("24.50")));
            assertEquals("MUG-1 net 24.50 VAT 5% 1.23 gross 25.73", shop.invoiceLine("MUG-1", "FOOD", amount("24.50")));
        }

        @Test
        @DisplayName("przeładowanie zastępuje całą tabelę: kategoria spoza nowej mapy przestaje istnieć")
        void reloadReplacesWholeTable() {
            ShopServices shop = newShop();
            shop.reloadRates(Map.of("BOOK", amount("0.05")));
            assertThrows(IllegalArgumentException.class, () -> shop.grossPrice("FOOD", amount("24.50")));
        }
    }

    @Nested
    @DisplayName("stan globalny")
    class GlobalState {
        /**
         * W start i krokach 1-2 przeładowanie w jednym sklepie zmienia ceny w każdym innym, bo rejestr jest globalny.
         * Od kroku 3 każdy {@code ShopAssembly} ma własny rejestr i testy przestają na siebie wpływać.
         */
        @Test
        @DisplayName("przeładowanie w jednym sklepie a ceny w drugim")
        void reloadInOneShopAndPricesInAnother() {
            ShopServices first = newShop();
            ShopServices second = newShop();
            first.reloadRates(NEW_RATES);
            BigDecimal expected = sharesGlobalRegistry() ? amount("96.12") : amount("93.45");
            assertEquals(expected, second.grossPrice("BOOK", amount("89.00")));
        }

        @Test
        @DisplayName("PriceCalculator ze stawkami podanymi w teście - bez rejestru (od kroku 1)")
        void priceCalculatorWithTestRates() {
            GrossPrices prices = priceCalculatorWith(category -> new BigDecimal("0.10"));
            assumeTrue(prices != null, "wariant nie ma jeszcze konstruktora z TaxRates");
            assertEquals(amount("110.00"), prices.grossPrice("ANYTHING", amount("100.00")));
        }
    }
}

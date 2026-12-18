package pl.training.exercises.m3.ex02c_read_only_catalog;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Kontrakt ćwiczenia m3/ex02c. Wspólny dla start (Twój kod) i solution. */
abstract class CatalogsContractTest {
    private static final Map<String, BigDecimal> PRICES = Map.of(
            "KAWA-1", new BigDecimal("49.99"),
            "KUBEK-2", new BigDecimal("19.90"));

    protected abstract Catalogs shop();

    protected abstract List<EditableView> editableSubtypes(Map<String, BigDecimal> prices);

    /** Hook: podtypy, które łamią kontrakt {@code changePrice} (start: ReadOnlyCatalog, cel: żaden). */
    protected abstract Set<String> knownViolations();

    @Nested
    @DisplayName("promocja")
    class Promotion {
        /** Pułapka: usunięcie {@code instanceof} bez zmiany hierarchii kończy się UnsupportedOperationException. */
        @Test
        @DisplayName("obniża ceny własnego katalogu i nie dotyka migawki partnera")
        void discountsOnlyOwnCatalog() {
            Catalogs shop = shop();
            shop.addPartnerFeed("partner", PRICES);
            shop.addOwnCatalog("sklep", PRICES);
            shop.discountAll(10);
            assertEquals(new BigDecimal("44.99"), shop.price("sklep", "KAWA-1"));
            assertEquals(new BigDecimal("17.91"), shop.price("sklep", "KUBEK-2"));
            assertEquals(new BigDecimal("49.99"), shop.price("partner", "KAWA-1"));
        }

        @Test
        @DisplayName("nieznany SKU: NoSuchElementException z nazwą katalogu")
        void unknownSku() {
            Catalogs shop = shop();
            shop.addPartnerFeed("partner", PRICES);
            var error = assertThrows(NoSuchElementException.class, () -> shop.price("partner", "X"));
            assertEquals("unknown sku X in partner", error.getMessage());
        }
    }

    @Nested
    @DisplayName("test kontraktowy changePrice")
    class EditableContract {
        @Test
        @DisplayName("warunek końcowy: po zmianie price(sku) zwraca nową cenę")
        void newPriceIsVisible() {
            for (EditableView catalog : editableSubtypes(PRICES)) {
                if (knownViolations().contains(catalog.type())) {
                    assertThrows(UnsupportedOperationException.class,
                            () -> catalog.changePrice("KAWA-1", new BigDecimal("39.99")), "znane naruszenie");
                    continue;
                }
                assertDoesNotThrow(() -> catalog.changePrice("KAWA-1", new BigDecimal("39.99")), catalog.type());
                assertEquals(new BigDecimal("39.99"), catalog.price("KAWA-1"), catalog.type());
            }
        }

        @Test
        @DisplayName("warunek wstępny: cena niedodatnia odrzucana tym samym wyjątkiem co w typie bazowym")
        void nonPositivePriceIsRejected() {
            for (EditableView catalog : editableSubtypes(PRICES)) {
                if (knownViolations().contains(catalog.type())) {
                    continue;
                }
                var error = assertThrows(IllegalArgumentException.class,
                        () -> catalog.changePrice("KAWA-1", BigDecimal.ZERO), catalog.type());
                assertEquals("price must be positive: 0", error.getMessage());
            }
        }

        @Test
        @DisplayName("lista znanych naruszeń jest aktualna")
        void knownViolationsAreStillThere() {
            List<String> types = editableSubtypes(PRICES).stream().map(EditableView::type).toList();
            assertTrue(types.containsAll(knownViolations()), "naruszenia już usunięte - wyczyść hook: " + types);
        }
    }
}

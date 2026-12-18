package pl.training.workshop.m5.s02_push_down;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Katalog z elektroniką, żywnością i kartą podarunkową. Wspólne dla start i wszystkich kroków. Testy rozmawiają
 * z katalogiem i produktami przez typy kontraktu; gwarancję i datę przydatności czytają przez rzutowanie na
 * {@link WarrantyInfo} i {@link Perishable}, które w start implementuje każdy produkt, a po kroku tylko podklasa.
 */
abstract class PushDownContractTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 18);

    /** Wiersze pliku importu. Karta podarunkowa ma wypełnioną kolumnę gwarancji - plik ma wspólne kolumny. */
    private static final List<ProductRow> ROWS = List.of(
            new ProductRow(ProductKind.ELECTRONICS, "Słuchawki BT-500", new BigDecimal("249.00"), 24, null),
            new ProductRow(ProductKind.FOOD, "Mleko 3,2%", new BigDecimal("4.29"), 0, TODAY),
            new ProductRow(ProductKind.FOOD, "Jogurt naturalny", new BigDecimal("2.49"), 0, TODAY.minusDays(1)),
            new ProductRow(ProductKind.GIFT_CARD, "Karta podarunkowa 100 zł", new BigDecimal("100.00"), 12, null));

    /** Hook wariantu: {@code new Catalog()}. */
    protected abstract CatalogOperations newCatalog();

    private CatalogOperations importedCatalog() {
        CatalogOperations catalog = newCatalog();
        catalog.importRows(ROWS);
        return catalog;
    }

    @Test
    @DisplayName("import ustawia gwarancję elektroniki")
    void importSetsWarrantyOfElectronics() {
        ProductView headphones = importedCatalog().products().get(0);
        assertEquals(24, ((WarrantyInfo) headphones).warrantyMonths());
    }

    /**
     * Łapie naiwny ruch: „uproszczenie” importera do {@code product.setWarrantyMonths(...)} dla każdego wiersza
     * (bez {@code instanceof}), póki metoda jest w {@code Product}. Karta podarunkowa rzuca wtedy
     * {@code UnsupportedOperationException} i cały import się przerywa.
     */
    @Test
    @DisplayName("wiersz karty podarunkowej z wypełnioną gwarancją importuje się bez błędu")
    void giftCardRowWithWarrantyImports() {
        assertEquals(4, importedCatalog().products().size());
    }

    @Test
    @DisplayName("raport przeterminowanych: tylko żywność po dacie przydatności")
    void expiredReportListsOnlyFoodPastItsDate() {
        assertEquals(List.of("Jogurt naturalny"), importedCatalog().expiredOn(TODAY));
    }

    /**
     * Łapie przepisanie warunku przy kopiowaniu metody w dół, np. na {@code !today.isBefore(expiryDate)}.
     * Przeniesienie ma skopiować metodę bez zmian, razem z granicą.
     */
    @Test
    @DisplayName("w dniu daty przydatności produkt nie jest przeterminowany, dzień później jest")
    void notExpiredOnExpiryDay() {
        Perishable milk = (Perishable) importedCatalog().products().get(1);
        assertEquals(TODAY, milk.expiryDate());
        assertFalse(milk.isExpired(TODAY));
        assertTrue(milk.isExpired(TODAY.plusDays(1)));
    }

    /**
     * Łapie usunięcie sprawdzenia {@code null} w {@code isExpired}, póki raport przegląda cały katalog
     * (start-krok 2): elektronika i karta nie mają daty, więc raport rzuciłby {@code NullPointerException}.
     */
    @Test
    @DisplayName("produkty bez daty przydatności nigdy nie trafiają do raportu")
    void productsWithoutExpiryNeverExpire() {
        assertEquals(List.of("Mleko 3,2%", "Jogurt naturalny"), importedCatalog().expiredOn(TODAY.plusYears(5)));
    }

    @Test
    @DisplayName("lista katalogowa przez typ bazowy Product bez zmian")
    void listingThroughBaseTypeIsUnchanged() {
        assertEquals(List.of(
                "Słuchawki BT-500: 249.00 zł",
                "Mleko 3,2%: 4.29 zł",
                "Jogurt naturalny: 2.49 zł",
                "Karta podarunkowa 100 zł: 100.00 zł"), importedCatalog().listing());
    }
}

package pl.training.workshop.m3.s03_cohesion_coupling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

/**
 * Kontrakt sceny m3/s03. Wybór magazynu, stan i wycena działają tak samo w każdym wariancie. Jedyna różnica
 * zachowania: od step1 marketplace nie może sprzedać więcej, niż jest (hook {@link #rejectsOverselling()}).
 */
abstract class FulfilmentContractTest {

    protected abstract Fulfilment fulfilment();

    protected abstract String variantPackage();

    /** Hook: czy marketplace odrzuca zamówienie ponad stan (start: nie - luka utrwalona; od step1: tak). */
    protected boolean rejectsOverselling() {
        return true;
    }

    /** Hook: objawy słabej spójności i silnego sprzężenia, które jeszcze są w wariancie. */
    protected abstract Set<String> remainingSmells();

    private Fulfilment shop() {
        Fulfilment shop = fulfilment();
        shop.stock("WAW-1", "mazowieckie", "KAWA-1", 1);
        shop.stock("WAW-2", "mazowieckie", "KAWA-1", 4);
        shop.stock("KRK-1", "małopolskie", "KAWA-1", 10);
        shop.stock("CEN", "centralny", "KAWA-1", 5);
        return shop;
    }

    private static Order order(String region, int quantity, boolean loyal) {
        return new Order("Z1", region, "KAWA-1", quantity, new BigDecimal("45.00"), loyal);
    }

    @Nested
    @DisplayName("sklep internetowy i telefon: ta sama reguła")
    class Channels {
        @Test
        @DisplayName("pierwszy magazyn w regionie z całą ilością (WAW-1 ma za mało, WAW-2 dokładnie tyle)")
        void firstRegionalWarehouseWithEnoughStock() {
            Fulfilment shop = shop();
            assertEquals("Z1: WAW-2 4 x KAWA-1 = 180.00", shop.placeOnline(order("mazowieckie", 4, false)));
            assertEquals(0, shop.available("WAW-2", "KAWA-1"));
            Fulfilment phone = shop();
            assertEquals("Z1: WAW-2 4 x KAWA-1 = 180.00", phone.placeByPhone(order("mazowieckie", 4, false)));
        }

        @Test
        @DisplayName("brak w regionie: magazyn centralny")
        void fallbackToCentral() {
            Fulfilment shop = shop();
            assertEquals("Z1: CEN 3 x KAWA-1 = 135.00", shop.placeByPhone(order("pomorskie", 3, false)));
            assertEquals(2, shop.available("CEN", "KAWA-1"));
        }

        @Test
        @DisplayName("brak także w centralnym: InsufficientStock i stan bez zmian")
        void insufficientEverywhere() {
            Fulfilment shop = shop();
            var error = assertThrows(InsufficientStock.class, () -> shop.placeOnline(order("pomorskie", 6, false)));
            assertEquals("insufficient stock for KAWA-1: available 5, requested 6", error.getMessage());
            assertEquals(5, shop.available("CEN", "KAWA-1"));
        }

        /**
         * Pułapka protokołu wywołań: {@code applyDiscount} przed {@code addLine} daje rabat 0. Każde
         * przestawienie wywołań przy przenoszeniu kodu zmienia kwotę (189.99 zamiast 180.49).
         */
        @Test
        @DisplayName("stały klient: 5% rabatu od wartości pozycji")
        void loyaltyDiscount() {
            Order order = new Order("Z2", "małopolskie", "KAWA-1", 4, new BigDecimal("47.497"), true);
            assertEquals("Z2: KRK-1 4 x KAWA-1 = 180.49", shop().placeOnline(order));
        }
    }

    @Nested
    @DisplayName("marketplace")
    class Marketplace {
        @Test
        @DisplayName("zawsze magazyn centralny")
        void alwaysCentral() {
            Fulfilment shop = shop();
            assertEquals("Z1: CEN 2 x KAWA-1 = 90.00", shop.importMarketplace(order("małopolskie", 2, false)));
            assertEquals(3, shop.available("CEN", "KAWA-1"));
        }

        /**
         * Start: trzeci klient settera nie sprawdzał stanu - stan schodzi do -1 (test charakteryzujący utrwala
         * lukę). Od step1 niezmiennik w {@code StockItem.reserve} obowiązuje na każdej ścieżce. To zmiana
         * zachowania - osobny commit i osobny test.
         */
        @Test
        @DisplayName("zamówienie ponad stan: start schodzi poniżej zera, od step1 odrzuca")
        void oversellingFromMarketplace() {
            Fulfilment shop = shop();
            if (rejectsOverselling()) {
                assertThrows(InsufficientStock.class, () -> shop.importMarketplace(order("x", 6, false)));
                assertEquals(5, shop.available("CEN", "KAWA-1"));
            } else {
                shop.importMarketplace(order("x", 6, false));
                assertEquals(-1, shop.available("CEN", "KAWA-1"));
            }
        }
    }

    @Test
    @DisplayName("miara: pozostałe objawy sprzężenia")
    void remainingCouplingSmells() {
        Set<String> found = new TreeSet<>();
        long filesKnowingCentral = 0;
        for (var file : Sources.javaFiles(variantPackage())) {
            String text = Sources.read(file);
            String name = file.getFileName().toString();
            if (text.contains("setAvailable(")) {
                found.add("setter stanu (reguła u klientów)");
            }
            if (name.equals("QuoteBuilder.java")) {
                found.add("protokół wywołań QuoteBuilder");
            }
            if (name.equals("StockServiceDelegate.java")) {
                found.add("płytki StockServiceDelegate");
            }
            if (text.contains("\"CEN\"")) {
                filesKnowingCentral++;
            }
        }
        if (filesKnowingCentral > 1) {
            found.add("wybór magazynu rozproszony");
        }
        assertEquals(new TreeSet<>(remainingSmells()), found);
    }
}

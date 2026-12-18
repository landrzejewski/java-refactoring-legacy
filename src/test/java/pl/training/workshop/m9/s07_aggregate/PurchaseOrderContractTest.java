package pl.training.workshop.m9.s07_aggregate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * Niezmienniki zamówienia zakupowego (slajd 9.7) zapisane jako testy wspólne dla wszystkich wariantów.
 *
 * <p>Limit zamówienia PO-1 to 1000,00 zł. Cennik: biurko DESK-01 400,00, krzesło CHAIR-07 350,00,
 * lampa LAMP-03 100,00, długopis PEN-01 1,50. Stan każdego produktu na start: 100 sztuk.
 *
 * <p>Świadome zmiany zachowania (to już nie refaktoryzacja, osobny commit i osobny test) opisują hooki:
 * {@link #everyPathEnforcesInvariants()} od kroku 1 i {@link #detectsConcurrentModification()} w kroku 4.
 * Hooki strukturalne {@link #rootIsOnlyEntry()} i {@link #stockIsSeparateAggregate()} sprawdzają budowę modelu.
 */
abstract class PurchaseOrderContractTest {
    private static final String ORDER = "PO-1";

    private Purchasing shop;
    private Runnable concurrentChange;
    private int remainingInterleavings;
    private int interleavings;
    private boolean interleaving;

    /** Druga „sesja”: wykonuje się między wczytaniem a zapisem zamówienia przez pierwszą. */
    private final BeforeSave beforeSave = orderId -> {
        if (concurrentChange != null && !interleaving && remainingInterleavings > 0) {
            interleaving = true;
            remainingInterleavings--;
            interleavings++;
            try {
                concurrentChange.run();
            } finally {
                interleaving = false;
            }
        }
    };

    /** Hook wariantu: punkt wejścia (konstruktor {@code PurchasingApp}). */
    protected abstract Purchasing newApp(Map<String, BigDecimal> prices, Map<String, Integer> stock, BeforeSave beforeSave);

    /** Hook wariantu: pakiet wariantu, do testów budowy modelu. */
    protected abstract String variantPackage();

    /** Od kroku 1: wszystkie ścieżki wejścia pilnują wszystkich niezmienników. W start - luki (charakteryzacja). */
    protected boolean everyPathEnforcesInvariants() {
        return false;
    }

    /** Od kroku 2: pozycje odwołują się do produktu przez identyfikator, lista pozycji nie jest wystawiona. */
    protected boolean rootIsOnlyEntry() {
        return false;
    }

    /** Od kroku 3: stan magazynu nie należy do grafu zamówienia. */
    protected boolean stockIsSeparateAggregate() {
        return false;
    }

    /** Krok 4: zapis sprawdza wersję, przypadek użycia ponawia z przeładowaniem. */
    protected boolean detectsConcurrentModification() {
        return false;
    }

    @BeforeEach
    void openOrder() {
        shop = newApp(
                Map.of("DESK-01", new BigDecimal("400.00"), "CHAIR-07", new BigDecimal("350.00"),
                        "LAMP-03", new BigDecimal("100.00"), "PEN-01", new BigDecimal("1.50")),
                Map.of("DESK-01", 100, "CHAIR-07", 100, "LAMP-03", 100, "PEN-01", 100),
                beforeSave);
        shop.openOrder(ORDER, new BigDecimal("1000.00"));
    }

    private void fillWithTwentyPens() {
        for (int i = 0; i < 20; i++) {
            shop.addAtCheckout(ORDER, "PEN-01", 1);
        }
    }

    private void assertRejectedOrAccepted(boolean rejected, Class<? extends RuntimeException> error, Executable action)
            throws Throwable {
        if (rejected) {
            assertThrows(error, action);
        } else {
            action.execute();
        }
    }

    @Nested
    @DisplayName("niezmienniki na ścieżce sklepu")
    class Checkout {
        @Test
        @DisplayName("dodanie pozycji zmienia sumę i zmniejsza stan magazynu")
        void addLineUpdatesTotalAndStock() {
            shop.addAtCheckout(ORDER, "DESK-01", 2);
            assertEquals(new OrderSnapshot(ORDER, "OPEN", List.of("DESK-01 x2"), new BigDecimal("800.00")), shop.order(ORDER));
            assertEquals(98, shop.stock("DESK-01"));
        }

        /** Łapie odwrócenie porównania: {@code >=} zamiast {@code >} odrzuciłoby zamówienie równe limitowi. */
        @Test
        @DisplayName("wartość równa limitowi jest dozwolona")
        void totalEqualToLimitIsAllowed() {
            shop.addAtCheckout(ORDER, "DESK-01", 2);
            shop.addAtCheckout(ORDER, "LAMP-03", 2);
            assertEquals(new BigDecimal("1000.00"), shop.order(ORDER).total());
        }

        @Test
        @DisplayName("odrzucone dodanie zostawia pozycje, sumę i magazyn bez zmian")
        void rejectedLineLeavesOrderUnchanged() {
            shop.addAtCheckout(ORDER, "DESK-01", 2);
            assertThrows(LimitExceeded.class, () -> shop.addAtCheckout(ORDER, "CHAIR-07", 1));
            assertEquals(new OrderSnapshot(ORDER, "OPEN", List.of("DESK-01 x2"), new BigDecimal("800.00")), shop.order(ORDER));
            assertEquals(100, shop.stock("CHAIR-07"));
        }

        @Test
        @DisplayName("dwudziesta pozycja przechodzi, dwudziesta pierwsza nie")
        void twentyFirstLineIsRejected() {
            fillWithTwentyPens();
            var error = assertThrows(TooManyLines.class, () -> shop.addAtCheckout(ORDER, "PEN-01", 1));
            assertEquals("order PO-1 has too many lines", error.getMessage());
            assertEquals(20, shop.order(ORDER).lines().size());
        }

        @Test
        @DisplayName("opłaconego zamówienia nie można zmienić")
        void paidOrderIsClosed() {
            shop.addAtCheckout(ORDER, "LAMP-03", 1);
            shop.markPaid(ORDER);
            var error = assertThrows(OrderClosed.class, () -> shop.addAtCheckout(ORDER, "LAMP-03", 1));
            assertEquals("order PO-1 is closed", error.getMessage());
            assertEquals("PAID", shop.order(ORDER).status());
        }

        /** Łapie zmianę kolejności strażników przy przenoszeniu do addLine: zamknięte i pełne zamówienie to OrderClosed. */
        @Test
        @DisplayName("zamknięte zamówienie z 20 pozycjami i za dużą kwotą: OrderClosed, bo status sprawdzamy najpierw")
        void closedCheckComesFirst() {
            fillWithTwentyPens();
            shop.markPaid(ORDER);
            assertThrows(OrderClosed.class, () -> shop.addAtCheckout(ORDER, "DESK-01", 3));
        }
    }

    @Nested
    @DisplayName("niezmienniki na pozostałych ścieżkach (w start: luki)")
    class OtherPaths {
        /**
         * Import przetwarza cały plik w jednej transakcji i pomija błędne wiersze. Łapie naiwne przeniesienie
         * wersji z CheckoutService („dodaj, potem sprawdź limit”) do addLine: odrzucona pozycja zostałaby
         * w zamówieniu i trafiła do bazy razem z resztą pliku. Zmiana stanu dopiero po wszystkich sprawdzeniach.
         */
        @Test
        @DisplayName("import pomija wiersz ponad limit i nie zostawia po nim śladu")
        void importSkipsRejectedRowWithoutTrace() {
            List<String> rejected = shop.importFile(ORDER, List.of("DESK-01;2", "CHAIR-07;1", "LAMP-03;2"));
            assertEquals(List.of("CHAIR-07;1 -> order PO-1 exceeds its approved limit"), rejected);
            assertEquals(new OrderSnapshot(ORDER, "OPEN", List.of("DESK-01 x2", "LAMP-03 x2"), new BigDecimal("1000.00")),
                    shop.order(ORDER));
            assertEquals(100, shop.stock("CHAIR-07"));
            assertEquals(98, shop.stock("LAMP-03"));
        }

        @Test
        @DisplayName("import nie dopisze 21. pozycji")
        void importRejectsTwentyFirstLine() {
            fillWithTwentyPens();
            List<String> rejected = shop.importFile(ORDER, List.of("PEN-01;1"));
            if (everyPathEnforcesInvariants()) {
                assertEquals(List.of("PEN-01;1 -> order PO-1 has too many lines"), rejected);
                assertEquals(20, shop.order(ORDER).lines().size());
            } else {
                assertEquals(List.of(), rejected); // luka: import liczył „> 20” zamiast „>= 20”
                assertEquals(21, shop.order(ORDER).lines().size());
            }
        }

        @Test
        @DisplayName("import nie zmieni opłaconego zamówienia")
        void importRejectsPaidOrder() {
            shop.markPaid(ORDER);
            List<String> rejected = shop.importFile(ORDER, List.of("PEN-01;1"));
            if (everyPathEnforcesInvariants()) {
                assertEquals(List.of("PEN-01;1 -> order PO-1 is closed"), rejected);
                assertEquals(List.of(), shop.order(ORDER).lines());
            } else {
                assertEquals(List.of(), rejected); // luka: import nie sprawdzał statusu
                assertEquals(List.of("PEN-01 x1"), shop.order(ORDER).lines());
            }
        }

        @Test
        @DisplayName("panel administracyjny nie przekroczy limitu")
        void adminRejectsOverLimit() throws Throwable {
            assertRejectedOrAccepted(everyPathEnforcesInvariants(), LimitExceeded.class,
                    () -> shop.addInAdminPanel(ORDER, "DESK-01", 3));
            assertEquals(everyPathEnforcesInvariants() ? 100 : 97, shop.stock("DESK-01"));
        }

        @Test
        @DisplayName("panel administracyjny nie dopisze 21. pozycji")
        void adminRejectsTwentyFirstLine() throws Throwable {
            fillWithTwentyPens();
            assertRejectedOrAccepted(everyPathEnforcesInvariants(), TooManyLines.class,
                    () -> shop.addInAdminPanel(ORDER, "PEN-01", 1));
        }

        @Test
        @DisplayName("panel administracyjny nie zmieni opłaconego zamówienia (sprawdzał to już w start)")
        void adminRejectsPaidOrder() {
            shop.markPaid(ORDER);
            assertThrows(OrderClosed.class, () -> shop.addInAdminPanel(ORDER, "PEN-01", 1));
        }
    }

    @Nested
    @DisplayName("dwie sesje zmieniają to samo zamówienie")
    class Concurrency {
        /**
         * Sesja A wczytuje pustą wersję i dodaje biurko (400). Zanim zapisze, sesja B wczytuje tę samą wersję,
         * dodaje dwa krzesła (700) i zapisuje. Każda zmiana osobno mieści się w limicie, razem nie.
         * Bez wersji zapis A nadpisuje zmianę B (lost update). Z wersją zapis A to konflikt, a po przeładowaniu
         * reguła widzi krzesła i odrzuca biurko.
         */
        @Test
        @DisplayName("zmiany mieszczące się osobno w limicie: lost update w start, LimitExceeded po ponowieniu w kroku 4")
        void concurrentAddsRespectLimit() {
            concurrentChange = () -> shop.addAtCheckout(ORDER, "CHAIR-07", 2);
            remainingInterleavings = 1;

            if (detectsConcurrentModification()) {
                assertThrows(LimitExceeded.class, () -> shop.addAtCheckout(ORDER, "DESK-01", 1));
                assertEquals(List.of("CHAIR-07 x2"), shop.order(ORDER).lines());
                assertEquals(100, shop.stock("DESK-01"));
            } else {
                shop.addAtCheckout(ORDER, "DESK-01", 1);
                assertEquals(List.of("DESK-01 x1"), shop.order(ORDER).lines()); // krzesła zniknęły
                assertEquals(99, shop.stock("DESK-01"));
            }
            assertEquals(98, shop.stock("CHAIR-07")); // magazyn wydał krzesła w obu wariantach
        }

        /**
         * Łapie rezerwację magazynu wewnątrz pętli ponowień przed zapisem zamówienia: skutek dla innego agregatu
         * wykonałby się przy każdej próbie, także tej zakończonej konfliktem.
         */
        @Test
        @DisplayName("konflikt rozwiązany ponowieniem: obie pozycje zostają, magazyn zmieniony dokładnie raz")
        void retryKeepsBothLinesAndReservesOnce() {
            concurrentChange = () -> shop.addAtCheckout(ORDER, "CHAIR-07", 2);
            remainingInterleavings = 1;

            shop.addAtCheckout(ORDER, "LAMP-03", 1);

            assertEquals(detectsConcurrentModification() ? List.of("CHAIR-07 x2", "LAMP-03 x1") : List.of("LAMP-03 x1"),
                    shop.order(ORDER).lines());
            assertEquals(99, shop.stock("LAMP-03"));
        }

        /** Łapie nieograniczone ponawianie: przy ciągłych konfliktach operacja kończy się błędem po 3 próbach. */
        @Test
        @DisplayName("ponowienia są ograniczone do 3 prób, potem konflikt trafia do wywołującego")
        void retriesAreBounded() {
            concurrentChange = () -> shop.addInAdminPanel(ORDER, "PEN-01", 1);
            remainingInterleavings = 10;

            if (detectsConcurrentModification()) {
                var error = assertThrows(ConcurrentModification.class, () -> shop.addAtCheckout(ORDER, "LAMP-03", 1));
                assertEquals("order PO-1 was modified concurrently", error.getMessage());
                assertEquals(3, interleavings);
                assertEquals(3, shop.order(ORDER).lines().size());
                assertEquals(100, shop.stock("LAMP-03"));
            } else {
                shop.addAtCheckout(ORDER, "LAMP-03", 1);
                assertEquals(1, interleavings);
                assertEquals(List.of("LAMP-03 x1"), shop.order(ORDER).lines());
            }
        }
    }

    @Nested
    @DisplayName("budowa modelu")
    class Structure {
        @Test
        @DisplayName("pozycja odwołuje się do produktu przez identyfikator, a zamówienie nie wystawia listy pozycji")
        void rootIsTheOnlyEntry() throws ClassNotFoundException {
            Class<?> line = Class.forName(variantPackage() + ".OrderLine");
            Class<?> order = Class.forName(variantPackage() + ".PurchaseOrder");
            boolean holdsProduct = Arrays.stream(line.getDeclaredFields())
                    .anyMatch(field -> field.getType().getSimpleName().equals("Product"));
            boolean exposesLines = Arrays.stream(order.getDeclaredMethods())
                    .anyMatch(method -> method.getName().equals("getLines") || method.getName().equals("setStatus"));
            assertEquals(!rootIsOnlyEntry(), holdsProduct);
            assertEquals(!rootIsOnlyEntry(), exposesLines);
        }

        @Test
        @DisplayName("stan magazynu nie należy do grafu zamówienia")
        void stockIsOutsideTheOrder() throws ClassNotFoundException {
            Class<?> product = Class.forName(variantPackage() + ".Product");
            boolean productHoldsStock = Arrays.stream(product.getDeclaredFields())
                    .anyMatch(field -> field.getName().equals("stock"));
            if (stockIsSeparateAggregate()) {
                assertFalse(productHoldsStock);
            } else {
                assertTrue(productHoldsStock);
            }
        }
    }
}

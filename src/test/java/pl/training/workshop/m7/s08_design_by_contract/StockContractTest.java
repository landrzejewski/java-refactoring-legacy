package pl.training.workshop.m7.s08_design_by_contract;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt rezerwacji w magazynie (slajd 7.8). Wspólny dla start i wszystkich kroków.
 *
 * <p>Kroki 2 i 3 świadomie zmieniają zachowanie dla błędnych wywołań, więc test rozgałęzia oczekiwanie przez
 * hooki {@link #checksPreconditions()} i {@link #reportsInsufficientStock()}. Wariant, który jeszcze nie ma
 * danej kontroli, ma przypięte obecne (złe) zachowanie: tak wygląda test charakteryzujący przed zmianą kontraktu.
 */
abstract class StockContractTest {
    private static final String SKU = "MUG-1";

    /** Hook wariantu: zwykła pozycja magazynowa. */
    protected abstract Stock newItem(String sku, int available);

    /** Hook wariantu: pozycja w przedsprzedaży. */
    protected abstract PreorderStock newPreorderItem(String sku, int available);

    /** Od kroku 2: warunek wstępny {@code quantity > 0}. */
    protected boolean checksPreconditions() {
        return false;
    }

    /** Od kroku 3: „za mało towaru” jako {@link InsufficientStock}, stan bez zmian. */
    protected boolean reportsInsufficientStock() {
        return false;
    }

    @Nested
    @DisplayName("poprawne wywołania")
    class ValidCalls {
        @Test
        @DisplayName("rezerwacja zmniejsza stan o zarezerwowaną ilość")
        void reserveDecreasesAvailable() {
            Stock item = newItem(SKU, 10);
            item.reserve(3);
            assertEquals(7, item.available());
        }

        /** Łapie niezmiennik zapisany jako {@code next > 0} albo odmowę zapisaną jako {@code quantity >= available}. */
        @Test
        @DisplayName("rezerwacja ostatniej sztuki zostawia dokładnie 0 i nie jest błędem")
        void reservingLastUnitLeavesZero() {
            Stock item = newItem(SKU, 10);
            item.reserve(10);
            assertEquals(0, item.available());
        }
    }

    @Nested
    @DisplayName("błędne wywołania (warunek wstępny, obowiązek klienta)")
    class Preconditions {
        @Test
        @DisplayName("ujemna ilość: start po cichu zwiększa stan, od kroku 2 IllegalArgumentException i stan bez zmian")
        void negativeQuantity() {
            Stock item = newItem(SKU, 10);
            if (checksPreconditions()) {
                var error = assertThrows(IllegalArgumentException.class, () -> item.reserve(-3));
                assertEquals("quantity must be positive", error.getMessage());
                assertEquals(10, item.available());
            } else {
                item.reserve(-3);
                assertEquals(13, item.available(), "przypięte ciche uszkodzenie: rezerwacja -3 dodaje 3 sztuki");
            }
        }

        /** Łapie warunek zapisany jako {@code quantity >= 0}: granica też należy do kontraktu. */
        @Test
        @DisplayName("ilość 0: start nic nie robi, od kroku 2 to błąd wywołującego")
        void zeroQuantity() {
            Stock item = newItem(SKU, 10);
            if (checksPreconditions()) {
                assertThrows(IllegalArgumentException.class, () -> item.reserve(0));
            } else {
                item.reserve(0);
            }
            assertEquals(10, item.available());
        }
    }

    @Nested
    @DisplayName("za mało towaru (przewidziany wynik, nie naruszenie kontraktu)")
    class InsufficientStockResult {
        /**
         * Łapie dwa naiwne ruchy: {@code require(quantity <= available)} (brak towaru to nie błąd klienta, więc nie
         * {@code IllegalArgumentException}) oraz sprawdzenie dopiero po zmianie pola (stan musi zostać 10).
         */
        @Test
        @DisplayName("start psuje stan przed wyjątkiem, od kroku 3 InsufficientStock i stan bez zmian")
        void insufficientStock() {
            Stock item = newItem(SKU, 10);
            if (reportsInsufficientStock()) {
                var result = assertThrows(InsufficientStock.class, () -> item.reserve(12));
                assertEquals(10, result.available());
                assertEquals(12, result.requested());
                assertEquals(10, item.available());
            } else {
                var error = assertThrows(RuntimeException.class, () -> item.reserve(12));
                assertEquals("not enough stock for MUG-1", error.getMessage());
                assertEquals(-2, item.available(), "przypięte: pole zmienione przed wyjątkiem, niezmiennik złamany");
            }
        }
    }

    @Nested
    @DisplayName("przedsprzedaż (podklasa, zasada Liskov)")
    class Preorder {
        /** Łapie podklasę, która odejmuje całą ilość ({@code available -= quantity}) i łamie niezmiennik bazy. */
        @Test
        @DisplayName("rezerwacja ponad stan nie robi stanu ujemnego - nadwyżka trafia na listę oczekujących")
        void overReservationKeepsInvariant() {
            PreorderStock item = newPreorderItem("CONSOLE-1", 10);
            item.reserve(12);
            assertEquals(0, item.available());
            assertEquals(2, item.backordered());
        }

        @Test
        @DisplayName("przy pustym magazynie cała ilość czeka na dostawę")
        void emptyStockBackordersEverything() {
            PreorderStock item = newPreorderItem("CONSOLE-1", 0);
            item.reserve(5);
            assertEquals(0, item.available());
            assertEquals(5, item.backordered());
        }

        @Test
        @DisplayName("w granicach stanu zachowuje się jak zwykła pozycja")
        void withinStockBehavesLikeBase() {
            PreorderStock item = newPreorderItem("CONSOLE-1", 10);
            item.reserve(4);
            assertEquals(6, item.available());
            assertEquals(0, item.backordered());
        }

        @Test
        @DisplayName("ujemna ilość podlega temu samemu warunkowi wstępnemu co w klasie bazowej")
        void negativeQuantityFollowsBaseContract() {
            PreorderStock item = newPreorderItem("CONSOLE-1", 10);
            if (checksPreconditions()) {
                assertThrows(IllegalArgumentException.class, () -> item.reserve(-3));
                assertEquals(10, item.available());
            } else {
                item.reserve(-3);
                assertEquals(13, item.available());
            }
            assertEquals(0, item.backordered());
        }
    }
}

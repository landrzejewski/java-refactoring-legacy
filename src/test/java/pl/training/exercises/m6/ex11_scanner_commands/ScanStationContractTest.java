package pl.training.exercises.m6.ex11_scanner_commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Zachowanie skanera magazynowego. Wspólne dla start (Twój kod) i solution. */
abstract class ScanStationContractTest {
    final InMemoryStock stock = new InMemoryStock();

    protected abstract ScanStation newStation(Stock stock);

    private String scan(String code, Map<String, String> params) {
        return newStation(stock).scan(code, params);
    }

    @Nested
    @DisplayName("kody dokładne")
    class ExactCodes {
        @Test
        @DisplayName("RECEIVE przyjmuje towar na lokalizację")
        void receiveAddsStock() {
            assertEquals("received 5 BOOK-1 @A1", scan("RECEIVE", Map.of("sku", "BOOK-1", "location", "A1", "qty", "5")));
            assertEquals(List.of("add BOOK-1@A1 5"), stock.log.events());
        }

        @Test
        @DisplayName("PICK zdejmuje towar albo odmawia, gdy go brakuje")
        void pickRemovesOrRefuses() {
            stock.given("MUG-1", "B2", 2);
            assertEquals("error: only 2 MUG-1 @B2", scan("PICK", Map.of("sku", "MUG-1", "location", "B2", "qty", "3")));
            assertEquals("picked 2 MUG-1 @B2", scan("PICK", Map.of("sku", "MUG-1", "location", "B2", "qty", "2")));
            assertEquals(List.of("remove MUG-1@B2 2"), stock.log.events());
        }

        @Test
        @DisplayName("MOVE: najpierw zdjęcie ze źródła, potem przyjęcie na cel")
        void moveRemovesThenAdds() {
            stock.given("CABLE-1", "A1", 10);
            assertEquals("moved 4 CABLE-1 A1->C3",
                    scan("MOVE", Map.of("sku", "CABLE-1", "location", "A1", "qty", "4", "to", "C3")));
            assertEquals(List.of("remove CABLE-1@A1 4", "add CABLE-1@C3 4"), stock.log.events());
        }

        /** Łapie: normalizację wielkości liter „jak w panelu zaplecza” - ten skaner porównuje przez equals. */
        @Test
        @DisplayName("kody są wrażliwe na wielkość liter: receive to nieznany kod")
        void codesAreCaseSensitive() {
            assertEquals("unknown code: receive", scan("receive", Map.of("sku", "BOOK-1", "location", "A1", "qty", "5")));
            assertEquals(List.of(), stock.log.events());
        }
    }

    @Nested
    @DisplayName("korekty ADJ_ (kolejność warunków)")
    class Adjustments {
        @Test
        @DisplayName("ADJ_DAMAGED: korekta o delta z powodem z kodu")
        void prefixAdjustmentUsesReasonFromCode() {
            stock.given("PHONE-1", "A1", 4);
            assertEquals("adjusted PHONE-1 @A1 by -1 (DAMAGED)",
                    scan("ADJ_DAMAGED", Map.of("sku", "PHONE-1", "location", "A1", "delta", "-1")));
            assertEquals(List.of("adjust PHONE-1@A1 -1 DAMAGED"), stock.log.events());
        }

        /**
         * Łapie: sprawdzanie prefiksu przed kodami dokładnymi. ADJ_ZERO pasuje do obu warunków, a w starym kodzie
         * wygrywał kod dokładny. Gałąź prefiksowa szukałaby parametru delta i rzuciła NumberFormatException.
         */
        @Test
        @DisplayName("ADJ_ZERO wygrywa z prefiksem ADJ_: zeruje stan bez parametru delta")
        void exactAdjZeroWinsOverPrefix() {
            stock.given("PHONE-1", "A1", 7);
            assertEquals("zeroed PHONE-1 @A1 (was 7)", scan("ADJ_ZERO", Map.of("sku", "PHONE-1", "location", "A1")));
            assertEquals(List.of("adjust PHONE-1@A1 -7 STOCKTAKE"), stock.log.events());
        }

        @Test
        @DisplayName("ADJ bez podkreślnika to nieznany kod")
        void adjWithoutUnderscoreIsUnknown() {
            assertEquals("unknown code: ADJ", scan("ADJ", Map.of("sku", "PHONE-1", "location", "A1", "delta", "1")));
        }
    }

    @Nested
    @DisplayName("kody nieznane i błędy")
    class Unknown {
        @Test
        @DisplayName("nieznany kod: odpowiedź unknown code, bez zmian stanu")
        void unknownCode() {
            assertEquals("unknown code: COUNT", scan("COUNT", Map.of()));
            assertEquals(List.of(), stock.log.events());
        }

        @Test
        @DisplayName("kod null kończy się NullPointerException, jak w starym kodzie")
        void nullCodeThrows() {
            assertThrows(NullPointerException.class, () -> scan(null, Map.of()));
        }
    }
}

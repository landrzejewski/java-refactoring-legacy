package pl.training.workshop.m7.s00_contract;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt importu linii zamówienia zapisany PRZED porządkami. Każdy test opisuje jedną obserwowalną cechę,
 * na której polegają klienci (prawo Hyruma), i każdy łapie jedną z czterech „kosmetycznych” zmian ze slajdu
 * „Zmiany zachowania ukryte w porządkowaniu”.
 *
 * <p>Zamierzona zmiana kontraktu (krok 3: {@code List.copyOf}) przełącza oczekiwania przez hook
 * {@link #returnsImmutableCopy()} - test zmienia się w tym samym commicie co kod.
 */
abstract class OrderLineImportContractTest {
    private static final RawLine BOOK = new RawLine("BOOK-1", 2, 89.00);
    private static final RawLine MUG = new RawLine("MUG-1", 1, 24.50);

    /** Hook wariantu: jak utworzyć importer w danym kroku. */
    protected abstract OrderLineImport newImporter();

    /** Hook zmiany kontraktu: od kroku 3 import zwraca niemodyfikowalną kopię i nie toleruje {@code null}. */
    protected boolean returnsImmutableCopy() {
        return false;
    }

    private final OrderLineImport importer = newImporter();

    @Nested
    @DisplayName("lista linii")
    class ListInput {
        @Test
        @DisplayName("poprawne linie wracają w tej samej kolejności")
        void validLinesAreReturnedInOrder() {
            assertEquals(List.of(BOOK, MUG), importer.importLines(List.of(BOOK, MUG)));
        }

        /** Łapie: dodanie na początku metody {@code if (lines.isEmpty()) throw ...} („sprawdzenie argumentu”). */
        @Test
        @DisplayName("pusta lista daje pusty wynik, bez wyjątku")
        void emptyListIsAccepted() {
            assertEquals(List.of(), importer.importLines(List.of()));
            assertEquals(0.0, importer.totalOf(List.of()));
        }

        /** Łapie: zamianę kolejności sprawdzeń (najpierw SKU, potem ilość) - inny komunikat dla klienta. */
        @Test
        @DisplayName("linia łamiąca obie reguły dostaje komunikat o ilości (ilość sprawdzana przed SKU)")
        void lineBreakingBothRulesReportsQuantity() {
            var broken = List.of(BOOK, new RawLine(" ", 0, 1.00));
            var error = assertThrows(IllegalArgumentException.class, () -> importer.importLines(broken));
            assertEquals("line 2: quantity must be positive", error.getMessage());
        }

        @Test
        @DisplayName("brak SKU przy poprawnej ilości ma własny komunikat")
        void missingSkuIsReported() {
            var error = assertThrows(IllegalArgumentException.class,
                    () -> importer.importLines(List.of(new RawLine("", 3, 1.00))));
            assertEquals("line 1: sku is required", error.getMessage());
        }

        /** Łapie: zastąpienie pętli kopiującej przez {@code List.copyOf} bez decyzji i bez zmiany testu. */
        @Test
        @DisplayName("pusty element (null): do kroku 3 pomijany, od kroku 3 NullPointerException")
        void nullElement() {
            List<RawLine> withGap = Arrays.asList(BOOK, null, MUG);
            if (returnsImmutableCopy()) {
                assertThrows(NullPointerException.class, () -> importer.importLines(withGap));
            } else {
                assertEquals(List.of(BOOK, MUG), importer.importLines(withGap));
            }
        }

        /** Łapie: to samo {@code List.copyOf} od drugiej strony - panel hurtowni dopisuje linie do wyniku. */
        @Test
        @DisplayName("wynik: do kroku 3 modyfikowalny, od kroku 3 niemodyfikowalny")
        void resultModifiability() {
            List<RawLine> result = importer.importLines(new ArrayList<>(List.of(BOOK)));
            if (returnsImmutableCopy()) {
                assertThrows(UnsupportedOperationException.class, () -> result.add(MUG));
            } else {
                result.add(MUG);
                assertEquals(List.of(BOOK, MUG), result);
            }
        }

        @Test
        @DisplayName("wynik jest kopią: zmiana listy wejściowej nie zmienia wyniku")
        void resultIsACopy() {
            List<RawLine> input = new ArrayList<>(List.of(BOOK));
            List<RawLine> result = importer.importLines(input);
            input.add(MUG);
            assertEquals(List.of(BOOK), result);
        }
    }

    @Nested
    @DisplayName("tekst CSV (stary punkt wejścia)")
    class CsvInput {
        @Test
        @DisplayName("tekst daje te same linie co lista")
        void csvGivesSameLines() {
            assertEquals(List.of(BOOK, MUG), importer.importLines("BOOK-1;2;89.0\nMUG-1;1;24.5"));
        }

        @Test
        @DisplayName("tekst ma te same komunikaty i tę samą kolejność sprawdzeń co lista")
        void csvHasSameValidation() {
            var error = assertThrows(IllegalArgumentException.class,
                    () -> importer.importLines("BOOK-1;2;89.0\n ;0;1.0"));
            assertEquals("line 2: quantity must be positive", error.getMessage());
        }

        /**
         * Łapie: przestawienie parsowania i walidacji przy delegowaniu. Start najpierw parsuje cały plik, dopiero
         * potem sprawdza linie, więc zepsuty wiersz 2 wygrywa z błędną ilością w wierszu 1.
         */
        @Test
        @DisplayName("zepsuty wiersz wykrywany przed walidacją linii (moment wyjątku należy do kontraktu)")
        void malformedRowWinsOverInvalidLine() {
            assertThrows(NumberFormatException.class, () -> importer.importLines("BOOK-1;0;89.0\nMUG-1;jeden;24.5"));
        }
    }

    @Nested
    @DisplayName("suma w double")
    class Total {
        /**
         * Łapie: „porządek” typu kwot z {@code double} na {@code BigDecimal}. 3 × 0,145 zł to w {@code double}
         * 0,43499999..., więc {@code Math.round} daje 0,43 zł. {@code BigDecimal} z HALF_UP dałby 0,44 zł.
         */
        @Test
        @DisplayName("3 śruby po 0,145 zł kosztują 0,43 zł - wynik double przypięty co do grosza")
        void doubleRoundingIsPinned() {
            assertEquals(0.43, importer.totalOf(List.of(new RawLine("SCREW-M4", 3, 0.145))));
        }

        @Test
        @DisplayName("suma kilku linii zaokrąglona do grosza")
        void totalOfSeveralLines() {
            assertEquals(202.50, importer.totalOf(List.of(BOOK, MUG)));
        }

        @Test
        @DisplayName("pusty element w sumie jest pomijany")
        void totalSkipsNull() {
            assertEquals(178.00, importer.totalOf(Arrays.asList(BOOK, null)));
        }
    }
}

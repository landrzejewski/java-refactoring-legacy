package pl.training.workshop.m6.s03_type_code_class;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Kody statusów na granicach systemu (baza, eksport CSV) i etykiety. Kody 1, 2, 3 to trwały format:
 * czyta go baza i księgowość, więc muszą zostać takie same w każdym wariancie.
 */
abstract class OrderRecordsContractTest {

    /** Hook wariantu: punkt wejścia zaplecza sklepu w danym kroku. */
    protected abstract OrderRecords newBackOffice();

    /**
     * Hook świadomej zmiany zachowania. Od kroku 2 pole ma typ wyliczeniowy, który nie przechowa kodu 42.
     * Nieznany kod zamienia się w SHIPPED i wraca jako 3. To już nie refaktoryzacja - patrz README.
     */
    protected boolean keepsUnknownCodeAsIs() {
        return true;
    }

    private static Map<String, Object> row(String id, int status) {
        return Map.of("id", id, "status", status);
    }

    @Nested
    @DisplayName("kody legacy na granicach")
    class LegacyCodes {
        /** Łapie zapis {@code ordinal()} (0, 1, 2) albo {@code name()} (NEW, PAID...) zamiast jawnego kodu. */
        @Test
        @DisplayName("eksport CSV zapisuje kody 1, 2, 3 i etykiety")
        void exportWritesLegacyCodesAndLabels() {
            String csv = newBackOffice().exportCsv(List.of(row("Z1", 1), row("Z2", 2), row("Z3", 3)));
            assertEquals("""
                    id;status;label
                    Z1;1;Nowe
                    Z2;2;Opłacone
                    Z3;3;Wysłane
                    """, csv);
        }

        /** Łapie wpisanie do wiersza wartości enuma, jego {@code ordinal()} albo nazwy zamiast liczby 2. */
        @Test
        @DisplayName("opłacenie nowego zamówienia zapisuje w wierszu liczbę 2")
        void markPaidWritesCodeTwo() {
            assertEquals(row("Z1", 2), newBackOffice().markPaid(row("Z1", 1)));
        }

        @Test
        @DisplayName("opłacenie opłaconego albo wysłanego zamówienia niczego nie zmienia")
        void markPaidLeavesOtherStatusesUntouched() {
            assertEquals(row("Z2", 2), newBackOffice().markPaid(row("Z2", 2)));
            assertEquals(row("Z3", 3), newBackOffice().markPaid(row("Z3", 3)));
        }
    }

    @Nested
    @DisplayName("nieznany kod w bazie (charakteryzacja)")
    class UnknownCode {
        /**
         * Stary kod opisuje każdą nieznaną wartość jako „Wysłane” i tak zostaje we wszystkich wariantach.
         * Łapie {@code fromCode} z {@code orElseThrow} wprowadzone „przy okazji” refaktoryzacji.
         */
        @Test
        @DisplayName("kod 42 ma etykietę Wysłane")
        void unknownCodeIsLabelledShipped() {
            String csv = newBackOffice().exportCsv(List.of(row("Z9", 42)));
            assertTrue(csv.endsWith(";Wysłane\n"), csv);
        }

        @Test
        @DisplayName("kod 42 w eksporcie: 42 w start i kroku 1, 3 od kroku 2 (świadoma zmiana)")
        void unknownCodeInExport() {
            String expected = keepsUnknownCodeAsIs() ? "Z9;42;Wysłane" : "Z9;3;Wysłane";
            assertEquals("id;status;label\n" + expected + "\n", newBackOffice().exportCsv(List.of(row("Z9", 42))));
        }
    }
}

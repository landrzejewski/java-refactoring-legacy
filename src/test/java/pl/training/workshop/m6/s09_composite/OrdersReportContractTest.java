package pl.training.workshop.m6.s09_composite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Approvals;

/**
 * Wynik eksportu zapisany PRZED wprowadzeniem Kompozytu. Każdy wariant (start, step1...) musi dać
 * dokładnie ten sam napis - znak w znak, także dla danych ze znakami specjalnymi (slajd 6.9:
 * „porównanie ze starym wynikiem obejmuje także dane ze znakami specjalnymi”).
 */
abstract class OrdersReportContractTest {
    static final Order PHONE_ORDER = new Order("ZAM-1", List.of(new Line("PHONE-1", 1), new Line("CABLE-1", 2)));
    static final Order EMPTY_ORDER = new Order("ZAM-2", List.of());
    static final Order BOOK_ORDER = new Order("ZAM-3", List.of(new Line("BOOK-1", 3)));

    /** Hook wariantu: punkt wejścia danego kroku. */
    protected abstract OrdersReport newReport();

    /** Hook wariantu: liczba pozycji policzona na drzewie albo {@code null}, gdy wariant nie ma drzewa (start-step3). */
    protected Integer lineCount(List<Order> orders) {
        return null;
    }

    private String render(Order... orders) {
        return newReport().render(List.of(orders));
    }

    @Nested
    @DisplayName("struktura dokumentu")
    class Structure {
        @Test
        @DisplayName("brak zamówień: para znaczników <orders></orders>, nie <orders/>")
        void noOrdersGiveOpenAndCloseTag() {
            assertEquals("<orders></orders>", render());
        }

        /** Łapie: kompozyt, który element bez dzieci zapisuje skrótem {@code <order id='ZAM-2'/>}. */
        @Test
        @DisplayName("zamówienie bez pozycji: para znaczników <order></order>")
        void orderWithoutLinesKeepsClosingTag() {
            assertEquals("<orders><order id='ZAM-2'></order></orders>", render(EMPTY_ORDER));
        }

        @Test
        @DisplayName("zagnieżdżenie: pozycje wewnątrz zamówień, zamówienia wewnątrz korzenia, w kolejności danych")
        void linesAreNestedInOrdersInOrder() {
            assertEquals("<orders>"
                    + "<order id='ZAM-1'><line sku='PHONE-1' qty='1'/><line sku='CABLE-1' qty='2'/></order>"
                    + "<order id='ZAM-3'><line sku='BOOK-1' qty='3'/></order>"
                    + "</orders>", render(PHONE_ORDER, BOOK_ORDER));
        }

        @Test
        @DisplayName("golden master: kilka zamówień, w tym puste i ze znakami specjalnymi")
        void goldenMaster() {
            Order special = new Order("ZAM-4", List.of(new Line("A&B", 1), new Line("<X>", 2), new Line("O'NEIL", 1)));
            Approvals.verify("m6-s09-orders.txt", render(PHONE_ORDER, EMPTY_ORDER, BOOK_ORDER, special));
        }
    }

    @Nested
    @DisplayName("znaki specjalne i wartości nieznane - zachowane jak w starym kodzie")
    class LegacyQuirks {
        /**
         * Łapie: „przy okazji” dodane escapowanie w liściu ({@code &amp;}). To poprawka błędu, czyli zmiana
         * wyniku - osobny commit z nowym testem, nie część refaktoryzacji.
         */
        @Test
        @DisplayName("SKU A&B zapisany surowo, bez encji &amp;")
        void ampersandIsWrittenRaw() {
            assertEquals("<orders><order id='ZAM-5'><line sku='A&B' qty='1'/></order></orders>",
                    render(new Order("ZAM-5", List.of(new Line("A&B", 1)))));
        }

        @Test
        @DisplayName("apostrof w SKU zapisany surowo (stary kod produkuje tu niepoprawny XML)")
        void apostropheIsWrittenRaw() {
            assertEquals("<orders><order id='ZAM-6'><line sku='O'NEIL' qty='1'/></order></orders>",
                    render(new Order("ZAM-6", List.of(new Line("O'NEIL", 1)))));
        }

        /** Łapie: {@code Objects.requireNonNull} w atrybucie - stary kod sklejał {@code "null"}. */
        @Test
        @DisplayName("brak SKU (null) zapisany jako tekst null, bez wyjątku")
        void nullSkuIsWrittenAsNullText() {
            assertEquals("<orders><order id='ZAM-7'><line sku='null' qty='0'/></order></orders>",
                    render(new Order("ZAM-7", List.of(new Line(null, 0)))));
        }

        @Test
        @DisplayName("lista zamówień null kończy się NullPointerException")
        void nullOrderListThrows() {
            assertThrows(NullPointerException.class, () -> newReport().render(null));
        }
    }

    @Nested
    @DisplayName("operacje na drzewie (krok 4)")
    class TreeOperations {
        @Test
        @DisplayName("lineCount liczy pozycje na drzewie, bez analizy napisu")
        void lineCountCountsLines() {
            Integer count = lineCount(List.of(PHONE_ORDER, EMPTY_ORDER, BOOK_ORDER));
            assumeTrue(count != null, "wariant nie ma jeszcze operacji na drzewie");
            assertEquals(3, count);
        }

        @Test
        @DisplayName("lineCount dla braku zamówień to 0")
        void lineCountOfNoOrdersIsZero() {
            Integer count = lineCount(List.of());
            assumeTrue(count != null, "wariant nie ma jeszcze operacji na drzewie");
            assertEquals(0, count);
        }
    }
}

package pl.training.workshop.m6.s12_template_method;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Oba raporty zapisane PRZED Form Template Method (krok 1 „Przebiegu refaktoryzacji do wzorca”).
 * Każdy wariant (start, step1...) musi dać identyczny tekst w obu formatach.
 *
 * <p>Najważniejsze są testy różnic między kopiami algorytmu (slajd „Utworzenie metody szablonowej”):
 * pomijanie zer tylko w CSV i zaokrąglenie sumy tylko w HTML. Przeniesienie którejkolwiek z nich do klasy
 * bazowej „dla obu” albo jej zgubienie przy wyciąganiu wspólnej metody zmienia jeden z raportów.
 */
abstract class SalesReportContractTest {
    private static final LocalDate MAR_1 = LocalDate.of(2026, 3, 1);
    private static final LocalDate MAR_2 = LocalDate.of(2026, 3, 2);

    /** Hook wariantu: raport CSV danego kroku. */
    protected abstract SalesReportRenderer newCsvReport();

    /** Hook wariantu: raport HTML danego kroku. */
    protected abstract SalesReportRenderer newHtmlReport();

    private static Sale sale(LocalDate date, String orderId, String amount) {
        return new Sale(date, orderId, new BigDecimal(amount));
    }

    private static final List<Sale> DAY = List.of(
            sale(MAR_2, "ZAM-2", "250.00"),
            sale(MAR_1, "ZAM-1", "100.00"),
            sale(MAR_2, "ZAM-5", "49.90"));

    @Nested
    @DisplayName("raport CSV")
    class Csv {
        @Test
        @DisplayName("dokładny tekst: nagłówek, wiersze rosnąco po dacie, suma")
        void exactOutput() {
            assertEquals("""
                    date;order;amount
                    2026-03-01;ZAM-1;100.00
                    2026-03-02;ZAM-2;250.00
                    2026-03-02;ZAM-5;49.90
                    total;399.90""", newCsvReport().render(DAY));
        }

        /** Łapie: „ujednolicenie” w klasie bazowej, które daje sumę z groszami także w CSV ("0.00" zamiast "0"). */
        @Test
        @DisplayName("pusta lista: sam nagłówek i suma 0 (bez groszy)")
        void emptyList() {
            assertEquals("date;order;amount\ntotal;0", newCsvReport().render(List.of()));
        }

        /** Łapie: zgubienie warunku przy wyciąganiu wspólnej pętli (zapomniany hak {@code includes}). */
        @Test
        @DisplayName("wiersz z kwotą zero jest pomijany (różnica o niejasnym statusie - zostaje)")
        void zeroRowIsSkipped() {
            String csv = newCsvReport().render(List.of(sale(MAR_1, "ZAM-1", "100.00"), sale(MAR_1, "ZAM-3", "0.00")));
            assertEquals("date;order;amount\n2026-03-01;ZAM-1;100.00\ntotal;100.00", csv);
        }

        /**
         * Łapie: sumowanie we wspólnym kroku po wszystkich wierszach, także pominiętych zerach. Zero nie zmienia
         * wartości sumy, ale {@code BigDecimal.add} bierze większą skalę: 12.5 + 0.00 daje 12.50, a nie 12.5.
         */
        @Test
        @DisplayName("pominięty wiersz zerowy nie zmienia skali sumy: total;12.5, a nie 12.50")
        void skippedZeroRowDoesNotChangeTotalScale() {
            String csv = newCsvReport().render(List.of(sale(MAR_1, "ZAM-1", "12.5"), sale(MAR_1, "ZAM-3", "0.00")));
            assertEquals("date;order;amount\n2026-03-01;ZAM-1;12.5\ntotal;12.5", csv);
        }

        /** Łapie: przeniesienie zaokrąglenia z HTML do wspólnej metody sumującej. */
        @Test
        @DisplayName("suma nie jest zaokrąglana")
        void totalIsNotRounded() {
            String csv = newCsvReport().render(List.of(sale(MAR_1, "ZAM-1", "10.005"), sale(MAR_1, "ZAM-2", "5.000")));
            assertEquals("date;order;amount\n2026-03-01;ZAM-1;10.005\n2026-03-01;ZAM-2;5.000\ntotal;15.005", csv);
        }
    }

    @Nested
    @DisplayName("raport HTML")
    class Html {
        @Test
        @DisplayName("dokładny tekst: tabela, wiersze rosnąco po dacie, suma")
        void exactOutput() {
            assertEquals("""
                    <table>
                    <tr><th>date</th><th>order</th><th>amount</th></tr>
                    <tr><td>2026-03-01</td><td>ZAM-1</td><td>100.00</td></tr>
                    <tr><td>2026-03-02</td><td>ZAM-2</td><td>250.00</td></tr>
                    <tr><td>2026-03-02</td><td>ZAM-5</td><td>49.90</td></tr>
                    <tr><td>total</td><td></td><td>399.90</td></tr>
                    </table>""", newHtmlReport().render(DAY));
        }

        @Test
        @DisplayName("pusta lista: sama tabela z nagłówkiem i suma 0.00")
        void emptyList() {
            assertEquals("""
                    <table>
                    <tr><th>date</th><th>order</th><th>amount</th></tr>
                    <tr><td>total</td><td></td><td>0.00</td></tr>
                    </table>""", newHtmlReport().render(List.of()));
        }

        /** Łapie: przeniesienie pomijania zer z CSV do klasy bazowej „dla porządku”. */
        @Test
        @DisplayName("wiersz z kwotą zero JEST pokazywany")
        void zeroRowIsShown() {
            String html = newHtmlReport().render(List.of(sale(MAR_1, "ZAM-3", "0.00")));
            assertEquals("""
                    <table>
                    <tr><th>date</th><th>order</th><th>amount</th></tr>
                    <tr><td>2026-03-01</td><td>ZAM-3</td><td>0.00</td></tr>
                    <tr><td>total</td><td></td><td>0.00</td></tr>
                    </table>""", html);
        }

        /** Łapie: zgubienie zaokrąglenia albo zmianę trybu na HALF_EVEN (15.005 dałoby 15.00). */
        @Test
        @DisplayName("suma zaokrąglana HALF_UP do 2 miejsc (różnica celowa - hak)")
        void totalIsRoundedHalfUp() {
            String html = newHtmlReport().render(List.of(sale(MAR_1, "ZAM-1", "10.005"), sale(MAR_1, "ZAM-2", "5.000")));
            assertEquals("<tr><td>total</td><td></td><td>15.01</td></tr>", html.lines().toList().get(4));
        }
    }

    @Nested
    @DisplayName("sortowanie (wspólny krok)")
    class Sorting {
        /** Łapie: „ulepszenie” wspólnego sortowania o drugi klucz (numer zamówienia) albo grupowanie w mapie po dacie. */
        @Test
        @DisplayName("sprzedaż z tego samego dnia zostaje w kolejności wejścia (sortowanie stabilne)")
        void sameDateKeepsInputOrder() {
            List<Sale> sales = List.of(sale(MAR_2, "ZAM-9", "1.00"), sale(MAR_2, "ZAM-2", "2.00"), sale(MAR_1, "ZAM-7", "3.00"));
            assertEquals("""
                    date;order;amount
                    2026-03-01;ZAM-7;3.00
                    2026-03-02;ZAM-9;1.00
                    2026-03-02;ZAM-2;2.00
                    total;6.00""", newCsvReport().render(sales));
            assertEquals(List.of("ZAM-7", "ZAM-9", "ZAM-2"), orderIdsIn(newHtmlReport().render(sales)));
        }

        /** Łapie: wspólne sortowanie napisane jako {@code sales.sort(...)} - na {@code List.of} rzuca wyjątek. */
        @Test
        @DisplayName("niemodyfikowalna lista wejściowa jest akceptowana")
        void acceptsImmutableList() {
            assertEquals(newCsvReport().render(new ArrayList<>(DAY)), newCsvReport().render(DAY));
            assertEquals(newHtmlReport().render(new ArrayList<>(DAY)), newHtmlReport().render(DAY));
        }

        /** Łapie: sortowanie w miejscu, które po cichu zmienia listę wywołującego. */
        @Test
        @DisplayName("lista wywołującego nie zmienia kolejności")
        void callersListIsNotReordered() {
            List<Sale> sales = new ArrayList<>(DAY);
            newCsvReport().render(sales);
            newHtmlReport().render(sales);
            assertEquals(DAY, sales);
        }

        private static List<String> orderIdsIn(String html) {
            return html.lines().filter(line -> line.contains("ZAM-"))
                    .map(line -> line.replaceAll(".*(ZAM-\\d+).*", "$1")).toList();
        }
    }
}

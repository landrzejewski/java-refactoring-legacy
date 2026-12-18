package pl.training.workshop.m3.s00_design_cost;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

/**
 * Kontrakt sceny m3/s00: trzy projekty (start, step1, step2) dają IDENTYCZNE wyniki. Różnią się dopiero
 * kosztem następnej zmiany - to pokazują miary w {@link CostOfChange}.
 */
abstract class SalesDocumentsContractTest {
    private static final Line BOOK = new Line("Pan Tadeusz", Category.BOOK, new BigDecimal("39.90"), 2);
    private static final Line COFFEE = new Line("Kawa", Category.FOOD, new BigDecimal("24.99"), 1);
    private static final Line PHONE = new Line("Telefon", Category.ELECTRONICS, new BigDecimal("1056.90"), 1);

    /** Hook wariantu: punkt wejścia danego projektu. */
    protected abstract SalesDocuments documents();

    /** Hook wariantu: pakiet z kodem projektu, np. {@code ...s00_design_cost.step1}. */
    protected abstract String variantPackage();

    /** Hook wariantu: w ilu plikach zapisano wiedzę o kategorii BOOK (miejsca do zmiany stawki książek). */
    protected abstract int filesKnowingBookRate();

    /** Hook wariantu: ile typów (plików .java) trzeba poznać, żeby zrozumieć liczenie VAT. */
    protected abstract int typesToUnderstand();

    @Test
    @DisplayName("koszyk liczy brutto dla każdej stawki: 5%, 8% i 23%")
    void cartTotalUsesRatePerCategory() {
        // 79.80 + 3.99 | 24.99 + 2.00 | 1056.90 + 243.09
        assertEquals(new BigDecimal("1410.77"), documents().cartTotal(List.of(BOOK, COFFEE, PHONE)));
    }

    @Test
    @DisplayName("faktura podaje netto, VAT i brutto")
    void invoiceSummary() {
        assertEquals("""
                Netto: 1161.69
                VAT: 249.08
                Brutto: 1410.77""", documents().invoice(List.of(BOOK, COFFEE, PHONE)));
    }

    @Test
    @DisplayName("paragon podaje kwotę brutto i literę PTU wynikającą ze stawki")
    void receiptLinesWithPtuLetters() {
        assertEquals(List.of("Pan Tadeusz x2 83.79 C", "Kawa x1 26.99 B", "Telefon x1 1299.99 A"),
                documents().receipt(List.of(BOOK, COFFEE, PHONE)));
    }

    /**
     * Ten test łapie niespójność, przed którą chroni DRY: gdy jedna z kopii reguły ma inną stawkę albo
     * inne zaokrąglenie, kwota brutto na fakturze różni się od kwoty w koszyku.
     */
    @Test
    @DisplayName("brutto na fakturze jest równe kwocie w koszyku")
    void invoiceAgreesWithCart() {
        List<Line> lines = List.of(BOOK, COFFEE);
        String gross = documents().invoice(lines).lines().toList().get(2);
        assertEquals("Brutto: " + documents().cartTotal(lines), gross);
    }

    /**
     * Pułapka: VAT liczony od sumy zamiast od każdej pozycji. 3 x 0.10 zł żywności to 3 x 0.01 zł VAT
     * (po zaokrągleniu pozycji), a nie 0.02 zł od sumy 0.30 zł. Łapie „uproszczenie” właściciela reguły.
     */
    @Test
    @DisplayName("VAT zaokrąglany od każdej pozycji osobno, nie od sumy")
    void vatRoundedPerLine() {
        Line candy = new Line("Cukierek", Category.FOOD, new BigDecimal("0.10"), 1);
        assertEquals("""
                Netto: 0.30
                VAT: 0.03
                Brutto: 0.33""", documents().invoice(List.of(candy, candy, candy)));
    }

    /** Miary kosztu zmiany „stawka VAT dla książek z 5% na 8%”. Opisują projekt, a nie zachowanie. */
    @Nested
    @DisplayName("koszt zmiany stawki dla książek (miary)")
    class CostOfChange {
        @Test
        @DisplayName("liczba plików, które znają kategorię BOOK")
        void filesToEdit() {
            Pattern book = Pattern.compile("\\bBOOK\\b");
            long files = Sources.javaFiles(variantPackage()).stream()
                    .map(Sources::read)
                    .filter(text -> book.matcher(text).find())
                    .count();
            assertEquals(filesKnowingBookRate(), files);
        }

        @Test
        @DisplayName("liczba typów, które trzeba zrozumieć")
        void typesToRead() {
            List<Path> files = Sources.javaFiles(variantPackage());
            assertEquals(typesToUnderstand(), files.size());
        }
    }
}

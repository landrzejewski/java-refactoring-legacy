package pl.training.exercises.m1.ex07_label_printer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m1.ex07_label_printer.start.LabelPrinter;

/**
 * Wzorzec testu luki (napisz najpierw własny): stara drukarka kontra dostarczone przepisanie na nazwanych
 * wejściach. Test przechodzi, gdy implementacje się RÓŻNIĄ - każda różnica to reguła z {@link #LOST_RULES}.
 */
@DisplayName("m1/ex07 luka przepisania")
class LabelRewriteGapTest {
    static final List<String> LOST_RULES = List.of(
            "bez polskich znaków (drukarka termiczna przewoźnika)",
            "kod pocztowy bez myślnika dostaje myślnik",
            "waga zaokrąglana w górę do 0,5 kg (rozliczenie przewoźnika)",
            "odbiorca ucięty do 30 znaków (szerokość pola)");

    private final LabelPrinting legacy = new LabelPrinter();
    private final LabelPrinting rewrite = new NaiveLabelPrinter();

    private void assertGap(Parcel parcel) {
        assertNotEquals(legacy.label(parcel), rewrite.label(parcel));
    }

    @Test
    @DisplayName("bez polskich znaków i krótka nazwa, kod z myślnikiem, waga 2.0: obie zgodne")
    void plainParcelMatches() {
        Parcel parcel = LabelPrinterContractTest.parcel("Anna Nowak", "90-001", "Lodz", "2.0");
        assertEquals(legacy.label(parcel), rewrite.label(parcel));
    }

    @Test
    @DisplayName("LUKA 1: Łódź - przepisanie drukuje ŁÓDŹ, której drukarka nie obsłuży")
    void gap1_polishCharacters() {
        assertGap(LabelPrinterContractTest.parcel("Anna", "90-001", "Łódź", "2.0"));
    }

    @Test
    @DisplayName("LUKA 2: kod 90001 - przepisanie nie dodaje myślnika")
    void gap2_zipWithoutDash() {
        assertGap(LabelPrinterContractTest.parcel("Anna", "90001", "Lodz", "2.0"));
    }

    @Test
    @DisplayName("LUKA 3: 1.2 kg - przepisanie drukuje 1.2 zamiast 1.5")
    void gap3_billedWeight() {
        assertGap(LabelPrinterContractTest.parcel("Anna", "90-001", "Lodz", "1.2"));
    }

    @Test
    @DisplayName("LUKA 4: długa nazwa odbiorcy - przepisanie jej nie ucina")
    void gap4_recipientWidth() {
        assertGap(LabelPrinterContractTest.parcel("Hurtownia Artykulow Gospodarstwa Domowego", "90-001", "Lodz", "2.0"));
    }

    @Test
    @DisplayName("po jednym teście luki na każdą zgubioną regułę")
    void lostRulesAreListed() {
        long gapTests = Arrays.stream(LabelRewriteGapTest.class.getDeclaredMethods())
                .filter(method -> method.getName().startsWith("gap"))
                .count();
        assertEquals(LOST_RULES.size(), gapTests);
    }
}

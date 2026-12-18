package pl.training.workshop.m1.s07_rewrite_vs_refactor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m1.s07_rewrite_vs_refactor.step3.InvoiceCalculator;
import pl.training.workshop.m1.s07_rewrite_vs_refactor.step3.LegacyInvoiceCalculation;

/**
 * Luka przepisania (slajd 1.7, „Ryzyka przepisania systemu”). Nie dziedziczy po kontrakcie: porównuje stary
 * kalkulator (za granicą z kroku 3) z „przepisanym” {@link NewInvoiceCalculator} na nazwanych wejściach.
 *
 * <p>Test przechodzi, gdy implementacje się RÓŻNIĄ - każda różnica to zgubiona reguła z listy
 * {@link #LOST_RULES}. Gdy ktoś przeniesie regułę do nowej implementacji, odpowiedni test padnie: wtedy usuwa
 * się regułę z listy, a test zamienia w sprawdzenie zgodności.
 */
@DisplayName("m1/s07 luka przepisania")
class RewriteGapTest {
    /** Jawna lista reguł, których przepisanie nie przeniosło. To pozycje do pełnego kosztu przepisania. */
    static final List<String> LOST_RULES = List.of(
            "VAT zaokrąglany per pozycja, nie od sumy",
            "VAT 0% dla nabywcy z unijnym NIP (WDT)",
            "minimalna faktura 0,01 zł (INC-2017-031)");

    private final InvoiceCalculation legacy = new LegacyInvoiceCalculation(new InvoiceCalculator());
    private final InvoiceCalculation rewrite = new NewInvoiceCalculator();

    private static List<InvoiceLine> lines(InvoiceLine... lines) {
        return List.of(lines);
    }

    @Test
    @DisplayName("na zwykłej fakturze obie implementacje są zgodne - dlatego przepisanie wygląda na gotowe")
    void ordinaryInvoiceMatches() {
        var input = lines(InvoiceRulesContractTest.line("100.00", VatCategory.STANDARD));
        assertEquals(legacy.calculate(input, InvoiceRulesContractTest.POLISH_BUYER),
                rewrite.calculate(input, InvoiceRulesContractTest.POLISH_BUYER));
    }

    @Test
    @DisplayName("LUKA 1: trzy pozycje po 0.10 - przepisanie liczy VAT od sumy (0.07 zamiast 0.06)")
    void gap1_perLineRounding() {
        InvoiceLine cheap = InvoiceRulesContractTest.line("0.10", VatCategory.STANDARD);
        var input = lines(cheap, cheap, cheap);
        assertNotEquals(legacy.calculate(input, InvoiceRulesContractTest.POLISH_BUYER).vat(),
                rewrite.calculate(input, InvoiceRulesContractTest.POLISH_BUYER).vat());
    }

    @Test
    @DisplayName("LUKA 2: nabywca DE... - przepisanie nalicza 23% zamiast 0%")
    void gap2_intraCommunitySupply() {
        var input = lines(InvoiceRulesContractTest.line("100.00", VatCategory.STANDARD));
        assertNotEquals(legacy.calculate(input, InvoiceRulesContractTest.GERMAN_BUYER).vat(),
                rewrite.calculate(input, InvoiceRulesContractTest.GERMAN_BUYER).vat());
    }

    @Test
    @DisplayName("LUKA 3: gratis - przepisanie wystawia fakturę 0.00, którą ERP odrzuci")
    void gap3_minimumInvoice() {
        var input = lines(InvoiceRulesContractTest.line("0.00", VatCategory.STANDARD));
        assertNotEquals(legacy.calculate(input, InvoiceRulesContractTest.POLISH_BUYER).gross(),
                rewrite.calculate(input, InvoiceRulesContractTest.POLISH_BUYER).gross());
    }

    /** Pilnuje, żeby lista i testy luk nie rozjechały się: każda zgubiona reguła ma swój test „gap…”. */
    @Test
    @DisplayName("lista zgubionych reguł jest jawna: po jednym teście luki na pozycję listy")
    void lostRulesAreListed() {
        long gapTests = Arrays.stream(RewriteGapTest.class.getDeclaredMethods())
                .filter(method -> method.getName().startsWith("gap"))
                .count();
        assertEquals(LOST_RULES.size(), gapTests);
    }
}

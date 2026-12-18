package pl.training.workshop.m1.s07_rewrite_vs_refactor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Zachowanie starego kalkulatora, w tym trzy reguły, których nie opisuje żadna dokumentacja (slajd 1.7,
 * „Ryzyka przepisania systemu”). Przechodzi na każdym wariancie - refaktoryzacja lokalna i opakowanie
 * interfejsem nie zmieniają zachowania. Nowa implementacja tego kontraktu NIE przechodzi (RewriteGapTest).
 */
abstract class InvoiceRulesContractTest {
    static final String POLISH_BUYER = "PL5260250274";
    static final String GERMAN_BUYER = "DE123456789";

    protected abstract InvoiceCalculation calculation();

    static InvoiceLine line(String net, VatCategory category) {
        return new InvoiceLine("SKU", new BigDecimal(net), category);
    }

    private InvoiceTotals calculate(String buyer, InvoiceLine... lines) {
        return calculation().calculate(List.of(lines), buyer);
    }

    private static void assertTotals(String net, String vat, String gross, InvoiceTotals totals) {
        assertEquals(List.of(net, vat, gross), List.of(totals.net().toPlainString(), totals.vat().toPlainString(),
                totals.gross().toPlainString()));
    }

    @Test
    @DisplayName("zwykła faktura: 100.00 po 23% i 40.00 po 5%")
    void ordinaryInvoice() {
        assertTotals("140.00", "25.00", "165.00",
                calculate(POLISH_BUYER, line("100.00", VatCategory.STANDARD), line("40.00", VatCategory.REDUCED)));
    }

    @Test
    @DisplayName("konsument bez NIP płaci VAT")
    void consumerWithoutVatIdPaysVat() {
        assertTotals("100.00", "23.00", "123.00", calculate(null, line("100.00", VatCategory.STANDARD)));
    }

    /** Reguła ukryta 1. Łapie „uproszczenie” do VAT liczonego od sumy netto (0.30 x 23% = 0.07). */
    @Test
    @DisplayName("REGUŁA UKRYTA 1: VAT zaokrąglany per pozycja - 3 x 0.10 daje VAT 0.06, nie 0.07")
    void vatRoundedPerLine() {
        InvoiceLine cheap = line("0.10", VatCategory.STANDARD);
        assertTotals("0.30", "0.06", "0.36", calculate(POLISH_BUYER, cheap, cheap, cheap));
    }

    /** Reguła ukryta 2: wewnątrzwspólnotowa dostawa towarów. */
    @Test
    @DisplayName("REGUŁA UKRYTA 2: nabywca z unijnym NIP (DE...) - VAT 0%")
    void euBuyerPaysZeroVat() {
        assertTotals("100.00", "0.00", "100.00", calculate(GERMAN_BUYER, line("100.00", VatCategory.STANDARD)));
    }

    @Test
    @DisplayName("nabywca z polskim NIP płaci VAT")
    void polishBuyerPaysVat() {
        assertTotals("100.00", "23.00", "123.00", calculate(POLISH_BUYER, line("100.00", VatCategory.STANDARD)));
    }

    /** Reguła ukryta 3: incydent INC-2017-031. Łapie „sprzątanie” warunku, który wygląda na martwy kod. */
    @Test
    @DisplayName("REGUŁA UKRYTA 3: faktura zerowa (gratis) ma netto i brutto 0.01 - wymaganie ERP")
    void zeroInvoiceBecomesOneGrosz() {
        assertTotals("0.01", "0.00", "0.01", calculate(POLISH_BUYER, line("0.00", VatCategory.STANDARD)));
    }
}

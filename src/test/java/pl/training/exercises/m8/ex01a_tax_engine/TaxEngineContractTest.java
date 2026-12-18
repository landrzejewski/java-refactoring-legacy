package pl.training.exercises.m8.ex01a_tax_engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import java.util.Properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt ćwiczenia: przy konfiguracji domyślnej (i przy {@code tax.engine=LEGACY}) faktura wygląda tak samo
 * jak w start. Przypadek „trzy linie po 0.99” rozróżnia zaokrąglanie w każdej linii (0.69) od zaokrąglania
 * sumy (0.68): pada, gdy stary kod zostanie „poprawiony” przy przenoszeniu albo gdy domyślną ścieżką stanie
 * się nowa reguła.
 */
abstract class TaxEngineContractTest {

    /** Hook: punkt wejścia {@code new InvoiceService(config)}. */
    protected abstract Invoicing invoicing(Properties config);

    protected static Properties config(String taxEngine) {
        Properties config = new Properties();
        if (taxEngine != null) {
            config.setProperty("tax.engine", taxEngine);
        }
        return config;
    }

    protected static InvoiceLine standard(int quantity, String unitNet) {
        return new InvoiceLine("towar", quantity, new BigDecimal(unitNet), false);
    }

    protected static InvoiceLine book(int quantity, String unitNet) {
        return new InvoiceLine("książka", quantity, new BigDecimal(unitNet), true);
    }

    protected static Invoice invoice(InvoiceLine... lines) {
        return new Invoice("FV/2026/0001", List.of(lines));
    }

    protected static final Invoice THREE_SMALL_LINES =
            invoice(standard(1, "0.99"), standard(1, "0.99"), standard(1, "0.99"));

    private void assertTotals(Properties config, Invoice invoice, String net, String tax, String gross) {
        InvoiceTotals totals = invoicing(config).totals(invoice);
        assertEquals(Money.pln(new BigDecimal(net)), totals.net());
        assertEquals(Money.pln(new BigDecimal(tax)), totals.tax());
        assertEquals(Money.pln(new BigDecimal(gross)), totals.gross());
    }

    @Test
    @DisplayName("domyślnie VAT jest zaokrąglany w każdej linii: 3 x 0.99 daje 0.69 VAT")
    void defaultRoundsTaxPerLine() {
        assertTotals(config(null), THREE_SMALL_LINES, "2.97", "0.69", "3.66");
    }

    @Test
    @DisplayName("tax.engine=LEGACY daje ten sam wynik co konfiguracja domyślna (okno wycofania)")
    void explicitLegacyKeepsPerLineRounding() {
        assertTotals(config("LEGACY"), THREE_SMALL_LINES, "2.97", "0.69", "3.66");
    }

    @Test
    @DisplayName("książki mają stawkę 5%")
    void reducedRateForBooks() {
        assertTotals(config(null), invoice(book(2, "89.00")), "178.00", "8.90", "186.90");
    }

    @Test
    @DisplayName("faktura z dwiema stawkami sumuje VAT obu stawek")
    void mixedRates() {
        assertTotals(config(null), invoice(standard(1, "100.00"), book(1, "89.00")), "189.00", "27.45", "216.45");
    }

    @Test
    @DisplayName("pusta faktura ma zera")
    void emptyInvoice() {
        assertTotals(config(null), invoice(), "0.00", "0.00", "0.00");
    }
}

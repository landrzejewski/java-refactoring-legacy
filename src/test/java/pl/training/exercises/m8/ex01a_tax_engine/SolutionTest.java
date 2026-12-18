package pl.training.exercises.m8.ex01a_tax_engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

/** Rozwiązanie przechodzi kontrakt start, a dodatkowo ma nowy tryb RULES - to już zmiana zachowania. */
@DisplayName("m8/ex01a solution")
final class SolutionTest extends TaxEngineContractTest {
    private static final Path DIR = Sources.dirOf("pl.training.exercises.m8.ex01a_tax_engine.solution");

    @Override
    protected Invoicing invoicing(Properties config) {
        return new pl.training.exercises.m8.ex01a_tax_engine.solution.InvoiceService(config);
    }

    @Test
    @DisplayName("tax.engine=RULES liczy VAT od sumy netto stawki: 3 x 0.99 daje 0.68")
    void rulesRoundsTaxOncePerRate() {
        InvoiceTotals totals = invoicing(config("RULES")).totals(THREE_SMALL_LINES);
        assertEquals(Money.pln(new BigDecimal("0.68")), totals.tax());
        assertEquals(Money.pln(new BigDecimal("3.65")), totals.gross());
    }

    @Test
    @DisplayName("interfejs TaxCalculator jest zapisany w typach docelowych (Money), bez double")
    void calculatorUsesTargetTypes() {
        String source = Sources.read(DIR.resolve("TaxCalculator.java")).replaceAll("(?s)/\\*.*?\\*/", "");
        assertTrue(source.contains("Money taxFor(Invoice"), source);
        assertFalse(source.contains("double"), source);
    }

    @Test
    @DisplayName("przełącznik jest oznaczony jako element przejściowy: ma właściciela i warunek usunięcia")
    void switchHasOwnerAndRemovalCondition() {
        String source = Sources.read(DIR.resolve("TaxEngine.java"));
        assertTrue(source.contains("właściciel"), "brak właściciela przełącznika");
        assertTrue(source.contains("usunąć"), "brak warunku usunięcia przełącznika");
    }
}

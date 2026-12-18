package pl.training.workshop.m2.s06_coverage_mutation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Slajd 2.6 „Wykonanie kodu a sprawdzenie wyniku” policzony na liczbach. Pokrycie mierzy wykonanie kodu,
 * a o tym, co zostało sprawdzone, decydują asercje.
 */
@DisplayName("m2/s06 pokrycie linii i gałęzi")
final class CoverageTest {
    @Test
    @DisplayName("refund(40, 100.00) bez asercji: 100% instrukcji, 50% gałęzi")
    void slideTestCoversAllLinesButHalfTheBranches() {
        var traced = new TracedRefundPolicy();
        traced.refund(40, new BigDecimal("100.00"));                      // test ze slajdu: brak asercji
        assertEquals(TracedRefundPolicy.STATEMENTS, traced.statements.size());
        assertEquals(TracedRefundPolicy.BRANCHES / 2, traced.branches.size());
    }

    @Test
    @DisplayName("dopisanie przypadku 10 dni: 100% gałęzi - ale wciąż zero asercji, czyli zero ochrony")
    void secondCaseCompletesBranchCoverage() {
        var traced = new TracedRefundPolicy();
        traced.refund(40, new BigDecimal("100.00"));
        traced.refund(10, new BigDecimal("100.00"));
        assertEquals(TracedRefundPolicy.BRANCHES, traced.branches.size());
    }
}

package pl.training.workshop.m2.s06_coverage_mutation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m2.s06_coverage_mutation.RefundMutants.Mutant;
import pl.training.workshop.m2.s06_coverage_mutation.RefundPolicyContractTest.RefundCase;

/**
 * Analiza mutacyjna w miniaturze: przypadki kontraktu uruchomione na ręcznie napisanych mutantach.
 * Mutant jest zabity, gdy co najmniej jeden przypadek daje inny wynik niż oczekiwany.
 */
@DisplayName("m2/s06 testy mutacyjne na ręcznych mutantach")
final class MutantKillTest {
    private static List<String> failingCases(RefundRules rules, List<RefundCase> cases) {
        return cases.stream()
                .filter(c -> !c.expectedAmount().equals(rules.refund(c.days(), c.paidAmount())))
                .map(RefundCase::name)
                .toList();
    }

    @Test
    @DisplayName("każdy nierównoważny mutant oblewa co najmniej jeden przypadek - wynik mutacyjny 4/4")
    void everyNonEquivalentMutantIsKilled() {
        for (Mutant mutant : RefundMutants.NON_EQUIVALENT) {
            assertTrue(!failingCases(mutant.rules(), RefundPolicyContractTest.CASES).isEmpty(),
                    "mutant przeżył: " + mutant.change());
        }
    }

    @Test
    @DisplayName("mutant równoważny (> 30 -> >= 31) przeżywa - i tak ma być")
    void equivalentMutantSurvives() {
        assertEquals(List.of(), failingCases(RefundMutants.EQUIVALENT.rules(), RefundPolicyContractTest.CASES));
    }

    /** Test ze slajdu: wywołanie bez asercji zabija tylko mutanty, które rzucają wyjątek. Te nie rzucają. */
    @Test
    @DisplayName("test bez asercji ze slajdu (refund(40, 100.00)) zabija 0 z 4 mutantów")
    void noAssertionTestKillsNothing() {
        int killed = 0;
        for (Mutant mutant : RefundMutants.NON_EQUIVALENT) {
            try {
                mutant.rules().refund(40, new BigDecimal("100.00"));   // brak asercji
            } catch (RuntimeException e) {
                killed++;
            }
        }
        assertEquals(0, killed);
    }

    /** Pokazuje, który przypadek zabija który mutant - bez granic 14/15 i 30/31 mutanty operatorów przeżyją. */
    @Test
    @DisplayName("bez przypadków granicznych przeżywają mutanty operatorów porównania")
    void withoutBoundariesComparisonMutantsSurvive() {
        List<RefundCase> withoutBoundaries = List.of(RefundPolicyContractTest.EARLY, RefundPolicyContractTest.DAY_40,
                RefundPolicyContractTest.BELOW_FEE);
        assertEquals(List.of(), failingCases(RefundMutants.NON_EQUIVALENT.get(0).rules(), withoutBoundaries));
        assertEquals(List.of(), failingCases(RefundMutants.NON_EQUIVALENT.get(3).rules(), withoutBoundaries));
    }
}

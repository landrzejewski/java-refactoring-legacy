package pl.training.exercises.m2.ex06_shipping_fee_mutants;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m2.ex06_shipping_fee_mutants.ShippingFeeCases.FeeCase;
import pl.training.exercises.m2.ex06_shipping_fee_mutants.ShippingFeeMutants.Mutant;

/** Wynik mutacyjny dla tablic przypadków: ile z pięciu mutantów zostało zabitych. */
@DisplayName("m2/ex06 testy mutacyjne")
final class MutantKillTest {
    private static boolean killed(Mutant mutant, List<FeeCase> cases) {
        return cases.stream().anyMatch(c -> !c.expectedFee().equals(mutant.fees().fee(c.value(), c.weightKg())));
    }

    private static List<String> survivors(List<FeeCase> cases) {
        return ShippingFeeMutants.TO_KILL.stream().filter(m -> !killed(m, cases)).map(Mutant::change).toList();
    }

    @Test
    @DisplayName("przypadki startowe: 100% linii i gałęzi, a przeżywają M1, M2 i M3 - mutanty granic")
    void starterCasesLeaveMutantsAlive() {
        assertEquals(List.of(
                "M1: >= 200 zamienione na > 200",
                "M2: <= 5 zamienione na < 5",
                "M3: <= 20 zamienione na < 20"), survivors(ShippingFeeCases.STARTER));
    }

    @Test
    @DisplayName("przypadki pełne: wszystkie 5 mutantów zabitych")
    void fullCasesKillAll() {
        assertEquals(List.of(), survivors(ShippingFeeCases.FULL));
    }

    @Test
    @DisplayName("mutant równoważny przeżywa każdy zestaw przypadków")
    void equivalentMutantSurvives() {
        assertFalse(killed(ShippingFeeMutants.EQUIVALENT, ShippingFeeCases.FULL));
        assertFalse(killed(ShippingFeeMutants.EQUIVALENT, ShippingFeeCases.STARTER));
    }
}

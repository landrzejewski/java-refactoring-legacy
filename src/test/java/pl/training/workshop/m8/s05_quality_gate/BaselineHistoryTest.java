package pl.training.workshop.m8.s05_quality_gate;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Zapadka w historii: stan bazowy kolejnych kroków może tylko maleć, nigdy nie zyskuje nowych wpisów. */
@DisplayName("m8/s05 historia stanu bazowego")
final class BaselineHistoryTest {
    private static final String SCENE = "pl.training.workshop.m8.s05_quality_gate.";

    @Test
    @DisplayName("step1 ⊇ step2 ⊇ step3: każdy krok tylko usuwa wpisy")
    void baselineOnlyShrinks() {
        List<List<String>> history = List.of("step1", "step2", "step3").stream()
                .map(step -> QualityGate.baseline(SCENE + step)).toList();
        for (int i = 1; i < history.size(); i++) {
            assertTrue(history.get(i - 1).containsAll(history.get(i)), "krok " + (i + 1) + " dodał wpis: " + history.get(i));
            assertTrue(history.get(i).size() <= history.get(i - 1).size());
        }
    }
}

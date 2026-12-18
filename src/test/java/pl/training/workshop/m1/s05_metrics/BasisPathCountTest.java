package pl.training.workshop.m1.s05_metrics;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * „V(G) to liczba testów potrzebnych do przejścia ścieżek bazowych” (slajd 1.5). Ten test pilnuje, że grupa
 * ścieżek bazowych w kontrakcie ma dokładnie V(G) testów - ani mniej (niepokryta ścieżka), ani więcej.
 */
@DisplayName("m1/s05 liczba testów = V(G)")
class BasisPathCountTest {

    @Test
    @DisplayName("grupa ścieżek bazowych ma dokładnie V(G) = 6 testów")
    void oneTestPerBasisPath() {
        long tests = Arrays.stream(LoyaltyPointsContractTest.BasisPaths.class.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(Test.class))
                .count();
        assertEquals(LoyaltyPointsContractTest.CYCLOMATIC_COMPLEXITY, tests);
    }
}

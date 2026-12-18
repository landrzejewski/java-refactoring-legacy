package pl.training.workshop.m2.s03_test_points;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Czułość testów (slajd 2.3): te same przypadki co w kontrakcie, uruchomione na ręcznie zrobionym mutancie
 * ({@code >} na {@code >=}). Gdyby wszystkie przeszły, granica 200.00 nie byłaby chroniona.
 */
@DisplayName("m2/s03 czułość testów na mutancie > -> >=")
final class SensitivityTest {
    private final OrderConfirmations mutant = new MutatedOrderConfirmationService(TestPointsContractTest.VAT);

    @Test
    @DisplayName("mutant oblewa dokładnie przypadek graniczny 200.00 - pozostałe go nie widzą")
    void onlyBoundaryCaseKillsTheMutant() {
        List<String> failing = TestPointsContractTest.CASES.stream()
                .filter(c -> !c.expected().equals(mutant.confirm(c.order()).total()))
                .map(TestPointsContractTest.TotalCase::name)
                .toList();
        assertEquals(List.of(TestPointsContractTest.EXACTLY_200.name()), failing);
    }

    @Test
    @DisplayName("bez przypadku 200.00 zestaw byłby zielony także dla mutanta")
    void withoutBoundaryCaseTheMutantSurvives() {
        long failing = TestPointsContractTest.CASES.stream()
                .filter(c -> c != TestPointsContractTest.EXACTLY_200)
                .filter(c -> !c.expected().equals(mutant.confirm(c.order()).total()))
                .count();
        assertEquals(0, failing);
    }
}

package pl.training.exercises.m2.ex02_loyalty_weekend;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/ex02 solution")
final class SolutionTest extends LoyaltyContractTest {
    @Override
    protected Loyalty newLoyalty() {
        return new pl.training.exercises.m2.ex02_loyalty_weekend.solution.LoyaltyPoints();
    }

    /** Rozwiązanie zawiera nową funkcję: to zmiana zachowania, więc oczekiwanie testu weekendowego jest inne. */
    @Override
    protected boolean doublesOnWeekend() {
        return true;
    }
}

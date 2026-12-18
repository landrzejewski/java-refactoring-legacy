package pl.training.exercises.m3.ex03_loyalty_account;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/ex03 solution")
final class SolutionTest extends LoyaltyContractTest {
    @Override
    protected Loyalty program() {
        return new pl.training.exercises.m3.ex03_loyalty_account.solution.LoyaltyProgram();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m3.ex03_loyalty_account.solution";
    }

    @Override
    protected Set<String> remainingSmells() {
        return Set.of();
    }
}

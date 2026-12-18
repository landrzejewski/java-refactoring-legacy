package pl.training.exercises.m7.ex02_loyalty_statement;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/ex02 solution")
final class SolutionTest extends LoyaltyStatementContractTest {
    @Override
    protected StatementGenerator newGenerator() {
        return new pl.training.exercises.m7.ex02_loyalty_statement.solution.LoyaltyStatement();
    }
}

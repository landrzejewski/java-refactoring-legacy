package pl.training.exercises.m9.ex07_loyalty_account;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/ex07 solution")
final class SolutionTest extends LoyaltyAccountContractTest {
    @Override
    protected LoyaltyAccounts newAccounts(Clock clock, BeforeSave beforeSave) {
        return new pl.training.exercises.m9.ex07_loyalty_account.solution.LoyaltyApp(clock, beforeSave);
    }

    @Override
    protected boolean everyPathEnforcesInvariants() {
        return true;
    }

    @Override
    protected boolean detectsConcurrentModification() {
        return true;
    }
}

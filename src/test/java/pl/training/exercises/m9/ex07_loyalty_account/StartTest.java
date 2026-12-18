package pl.training.exercises.m9.ex07_loyalty_account;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/ex07 start")
final class StartTest extends LoyaltyAccountContractTest {
    @Override
    protected LoyaltyAccounts newAccounts(Clock clock, BeforeSave beforeSave) {
        return new pl.training.exercises.m9.ex07_loyalty_account.start.LoyaltyApp(clock, beforeSave);
    }
}

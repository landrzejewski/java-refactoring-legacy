package pl.training.exercises.m8.ex03_birthday_points;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/ex03 start")
final class StartTest extends BirthdayPointsContractTest {
    @Override
    protected LoyaltyPoints program(Clock clock) {
        return pl.training.exercises.m8.ex03_birthday_points.start.LoyaltyProgram.create(clock);
    }
}

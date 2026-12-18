package pl.training.exercises.m8.ex01b_returns_api;

import java.time.Clock;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/ex01b start")
final class StartTest extends ReturnsApiContractTest {
    @Override
    protected ReturnsApi api(ReturnsDatabase db, Clock clock) {
        return pl.training.exercises.m8.ex01b_returns_api.start.ReturnsApplication.api(db, clock);
    }
}

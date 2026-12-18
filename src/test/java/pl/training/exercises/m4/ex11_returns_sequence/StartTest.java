package pl.training.exercises.m4.ex11_returns_sequence;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/ex11 start")
final class StartTest extends ReturnsCharacterizationTest {
    @Override
    protected ReturnsDesk newDesk(RefundGateway gateway, Mailer mailer) {
        return new pl.training.exercises.m4.ex11_returns_sequence.start.ReturnsService(gateway, mailer);
    }
}

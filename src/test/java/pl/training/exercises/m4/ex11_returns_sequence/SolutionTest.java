package pl.training.exercises.m4.ex11_returns_sequence;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m4/ex11 solution")
final class SolutionTest extends ReturnsCharacterizationTest {
    @Override
    protected ReturnsDesk newDesk(RefundGateway gateway, Mailer mailer) {
        return new pl.training.exercises.m4.ex11_returns_sequence.solution.ReturnsService(gateway, mailer);
    }
}

package pl.training.exercises.m6.ex17_single_channel;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex17 solution")
final class SolutionTest extends OrderNotificationsContractTest {
    @Override
    protected OrderNotifications newNotifier(Mailer mailer) {
        return new pl.training.exercises.m6.ex17_single_channel.solution.OrderNotifier(mailer);
    }

    @Override
    protected boolean patternRemoved() {
        return true;
    }
}

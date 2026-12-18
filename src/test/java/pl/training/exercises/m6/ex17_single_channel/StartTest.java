package pl.training.exercises.m6.ex17_single_channel;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex17 start")
final class StartTest extends OrderNotificationsContractTest {
    @Override
    protected OrderNotifications newNotifier(Mailer mailer) {
        return new pl.training.exercises.m6.ex17_single_channel.start.OrderNotifier(mailer);
    }
}

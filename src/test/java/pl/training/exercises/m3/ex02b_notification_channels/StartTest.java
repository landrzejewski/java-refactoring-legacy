package pl.training.exercises.m3.ex02b_notification_channels;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/ex02b start")
final class StartTest extends NotificationsContractTest {
    @Override
    protected Notifications notifier(Outbox outbox) {
        return new pl.training.exercises.m3.ex02b_notification_channels.start.Notifier(outbox);
    }
}

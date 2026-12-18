package pl.training.exercises.m1.ex06_notification_patches;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m1/ex06 start")
final class StartTest extends NotificationsContractTest {
    @Override
    protected Notifications composer() {
        return new pl.training.exercises.m1.ex06_notification_patches.start.NotificationComposer();
    }
}

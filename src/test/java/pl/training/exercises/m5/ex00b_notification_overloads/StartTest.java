package pl.training.exercises.m5.ex00b_notification_overloads;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex00b_notification_overloads.start.NotificationQueue;

@DisplayName("m5/ex00b start")
final class StartTest extends NotificationQueueContractTest {
    @Override
    protected QueueOperations newQueue(MessageGateway gateway) {
        return new NotificationQueue(gateway);
    }
}

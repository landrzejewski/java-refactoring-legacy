package pl.training.exercises.m5.ex00b_notification_overloads;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex00b_notification_overloads.solution.NotificationQueue;

@DisplayName("m5/ex00b solution")
final class SolutionTest extends NotificationQueueContractTest {
    @Override
    protected QueueOperations newQueue(MessageGateway gateway) {
        return new NotificationQueue(gateway);
    }
}

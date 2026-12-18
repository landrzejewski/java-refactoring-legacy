package pl.training.exercises.m3.ex02b_notification_channels;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m3/ex02b solution")
final class SolutionTest extends NotificationsContractTest {
    @Override
    protected Notifications notifier(Outbox outbox) {
        return new pl.training.exercises.m3.ex02b_notification_channels.solution.Notifier(outbox);
    }

    /** Kanał push to nowa funkcja: osobny commit i osobne testy. */
    @Override
    protected List<String> channels() {
        return List.of("email", "sms", "push");
    }

    @Test
    @DisplayName("push: prefiks [ShopLegacy] i limit 100 znaków")
    void push() {
        assertEquals("[ShopLegacy] Rabat 10%", notifier((c, r, b) -> { }).format("push", "Rabat 10%"));
        assertEquals(100, notifier((c, r, b) -> { }).maxLength("push"));
    }
}

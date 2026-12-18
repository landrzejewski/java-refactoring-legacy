package pl.training.exercises.m3.ex02b_notification_channels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/** Kontrakt ćwiczenia m3/ex02b. Kanały wariantu to hook {@link #channels()}: rozwiązanie dodaje push. */
abstract class NotificationsContractTest {
    private final EventLog log = new EventLog();
    private final Outbox outbox = (channel, recipient, body) -> log.record(channel + " " + recipient + " " + body);

    protected abstract Notifications notifier(Outbox outbox);

    /** Hook: kanały obsługiwane przez wariant. */
    protected List<String> channels() {
        return List.of("email", "sms");
    }

    @Test
    @DisplayName("e-mail: nagłówek sklepu i limit 2000 znaków")
    void email() {
        notifier(outbox).send("email", "anna@example.com", "Zamówienie Z1 wysłane");
        assertEquals(List.of("email anna@example.com Sklep ShopLegacy\n\nZamówienie Z1 wysłane"), log.events());
        assertEquals(2000, notifier(outbox).maxLength("email"));
    }

    @Test
    @DisplayName("SMS: prefiks SHOP i limit 160 znaków")
    void sms() {
        notifier(outbox).send("sms", "+48600100200", "Paczka w drodze");
        assertEquals(List.of("sms +48600100200 SHOP: Paczka w drodze"), log.events());
    }

    @Test
    @DisplayName("za długa wiadomość: komunikat z długością i limitem, nic nie wysłano")
    void tooLongMessage() {
        String message = "x".repeat(161);
        var error = assertThrows(IllegalArgumentException.class,
                () -> notifier(outbox).send("sms", "+48600100200", message));
        assertEquals("message too long for sms: 161 > 160", error.getMessage());
        assertEquals(List.of(), log.events());
    }

    @Test
    @DisplayName("dokładnie 160 znaków w SMS przechodzi")
    void exactlyLimitIsAllowed() {
        notifier(outbox).send("sms", "+48600100200", "y".repeat(160));
        assertEquals(1, log.count("sms"));
    }

    @Test
    @DisplayName("nieznany kanał: ten sam komunikat w każdej operacji")
    void unknownChannel() {
        for (Runnable operation : List.<Runnable>of(
                () -> notifier(outbox).maxLength("fax"),
                () -> notifier(outbox).format("fax", "x"),
                () -> notifier(outbox).send("fax", "123", "x"))) {
            assertEquals("unknown channel: fax", assertThrows(IllegalArgumentException.class, operation::run).getMessage());
        }
    }

    /** Pułapka OCP: nowy kanał dopisany do dwóch z trzech switchy wychodzi dopiero w czasie działania. */
    @Test
    @DisplayName("każdy kanał obsługuje wszystkie operacje")
    void everyChannelSupportsEveryOperation() {
        for (String channel : channels()) {
            int limit = notifier(outbox).maxLength(channel);
            String body = notifier(outbox).format(channel, "test");
            notifier(outbox).send(channel, "klient", "test");
            assertEquals(channel + " klient " + body, log.events().getLast(), channel);
            assertEquals(true, limit > 0, channel);
        }
    }
}

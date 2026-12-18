package pl.training.exercises.m5.ex00b_notification_overloads;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Kolejka powiadomień. Wspólne dla start (Twój kod) i solution. Kolejka trzyma powiadomienia w zmiennych typu
 * bazowego, więc testy widzą, które przeciążenie {@code send} wybrał kompilator.
 */
abstract class NotificationQueueContractTest {
    private final EventLog log = new EventLog();
    private final MessageGateway gateway = (channel, recipient, text) -> log.record(channel + " " + recipient + ": " + text);

    /** {@code new NotificationQueue(gateway)}. */
    protected abstract QueueOperations newQueue(MessageGateway gateway);

    /**
     * Łapie naiwny ruch: scalenie list w {@code List<Notification>} przy żywych przeciążeniach. Pętla woła wtedy
     * {@code send(Notification)} i SMS idzie jako e-mail na numer telefonu.
     */
    @Test
    @DisplayName("flush wysyła SMS kanałem sms z prefiksem, a e-mail kanałem email")
    void flushUsesChannelOfEachNotification() {
        QueueOperations queue = newQueue(gateway);
        queue.queueSms("N1", "+48600100200", "Paczka w drodze");
        queue.queueEmail("N2", "jan@example.com", "Faktura FV/1");
        assertEquals(2, queue.flush());
        // kolejność między kanałami nie należy do kontraktu kolejki - porównujemy posortowane
        assertEquals(List.of(
                "email jan@example.com: Faktura FV/1",
                "sms +48600100200: [Sklep] Paczka w drodze"), log.events().stream().sorted().toList());
    }

    @Test
    @DisplayName("flush opróżnia kolejkę")
    void flushEmptiesQueue() {
        QueueOperations queue = newQueue(gateway);
        queue.queueEmail("N2", "jan@example.com", "Faktura FV/1");
        queue.flush();
        assertEquals(0, queue.flush());
        assertEquals(1, log.count("email"));
    }

    @Test
    @DisplayName("długi SMS jest skracany do 160 znaków razem z prefiksem")
    void longSmsIsShortened() {
        QueueOperations queue = newQueue(gateway);
        queue.queueSms("N1", "+48600100200", "x".repeat(200));
        queue.flush();
        String sent = log.events().getFirst().substring("sms +48600100200: ".length());
        assertEquals(160, sent.length());
        assertEquals("[Sklep] " + "x".repeat(149) + "...", sent);
    }

    /**
     * Łapie naiwny ruch: uproszczenie {@code resend} do {@code sender.send(notification)} przy żywych przeciążeniach
     * („i tak wszystko to Notification”). Wyszukany SMS ma typ zmiennej {@code Notification}.
     */
    @Test
    @DisplayName("ponowna wysyłka SMS wyszukanego po identyfikatorze idzie kanałem sms")
    void resendFoundSmsUsesSmsChannel() {
        QueueOperations queue = newQueue(gateway);
        queue.queueSms("N1", "+48600100200", "Paczka w drodze");
        queue.flush();
        log.clear();
        queue.resend("N1");
        assertEquals(List.of("sms +48600100200: [Sklep] Paczka w drodze"), log.events());
    }

    @Test
    @DisplayName("ponowna wysyłka niewysłanego powiadomienia: wyjątek z identyfikatorem")
    void resendOfUnsentIsRejected() {
        QueueOperations queue = newQueue(gateway);
        queue.queueEmail("N2", "jan@example.com", "Faktura FV/1");
        var error = assertThrows(IllegalArgumentException.class, () -> queue.resend("N2"));
        assertEquals("no sent notification N2", error.getMessage());
    }

    @Test
    @DisplayName("powiadomienie przez typ bazowy zwraca odbiorcę i treść bez prefiksu")
    void notificationThroughBaseType() {
        NotificationInfo sms = newQueue(gateway).queueSms("N1", "+48600100200", "Paczka w drodze");
        assertEquals("+48600100200", sms.recipient());
        assertEquals("Paczka w drodze", sms.text());
    }
}

package pl.training.workshop.m4.s09_encapsulate_conditional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Reguły anulowania i zwrotu zapisane przed hermetyzacją warunku (slajdy 4.9). Zamówienie opłacone
 * 1 marca o 12:00, granica okresu: 15 marca, 12:00.
 *
 * @param <O> klasa {@code Order} wariantu
 */
abstract class CancellationContractTest<O> {
    private static final LocalDateTime PAID_AT = LocalDateTime.of(2026, 3, 1, 12, 0);
    private static final LocalDateTime BOUNDARY = PAID_AT.plusDays(14);

    private final EventLog log = new EventLog();
    private final Payments payments = orderId -> log.record("refund " + orderId);

    protected abstract O newOrder(String id, Status status, LocalDateTime paidAt, LocalDateTime shippedAt);

    /** {@code new OrderCancellationController(payments).canCancel(order, now)} */
    protected abstract boolean canCancel(O order, LocalDateTime now, Payments payments);

    /** {@code new OrderCancellationController(payments).cancel(order, now)} */
    protected abstract String cancel(O order, LocalDateTime now, Payments payments);

    /** {@code new RefundPolicy().canRefund(order, now)} */
    protected abstract boolean canRefund(O order, LocalDateTime now);

    protected abstract Status statusOf(O order);

    private O paid() {
        return newOrder("ZAM-1", Status.PAID, PAID_AT, null);
    }

    @Test
    @DisplayName("opłacone 3 dni temu: można anulować, anulowanie zwraca pieniądze i zmienia status")
    void paidOrderCanBeCancelled() {
        O order = paid();
        LocalDateTime now = PAID_AT.plusDays(3);
        assertTrue(canCancel(order, now, payments));
        assertEquals("CANCELLED", cancel(order, now, payments));
        assertEquals(Status.CANCELLED, statusOf(order));
        assertEquals(List.of("refund ZAM-1"), log.events());
    }

    /**
     * Łapie zastąpienie warunku zwrotu wywołaniem {@code isCancellable} (różnią się granicą: {@code isAfter}
     * kontra {@code !isBefore}) oraz pomylenie zaprzeczenia {@code isAfter} z {@code isBefore}.
     */
    @Test
    @DisplayName("dokładnie 14 dni po płatności: anulować już nie można, zwrot jeszcze tak")
    void exactlyFourteenDaysAfterPayment() {
        assertFalse(canCancel(paid(), BOUNDARY, payments));
        assertTrue(canRefund(paid(), BOUNDARY));
    }

    @Test
    @DisplayName("minutę przed granicą obie reguły pozwalają, minutę po - żadna")
    void aroundTheBoundary() {
        assertTrue(canCancel(paid(), BOUNDARY.minusMinutes(1), payments));
        assertTrue(canRefund(paid(), BOUNDARY.minusMinutes(1)));
        assertFalse(canCancel(paid(), BOUNDARY.plusMinutes(1), payments));
        assertFalse(canRefund(paid(), BOUNDARY.plusMinutes(1)));
    }

    /**
     * Łapie wyodrębnienie części warunku do zmiennych liczonych z góry ({@code paidAt().plusDays(14)} przed
     * sprawdzeniem statusu) albo zmianę kolejności części: dla NEW {@code paidAt} jest {@code null}.
     */
    @Test
    @DisplayName("nowe zamówienie (paidAt == null): nie można anulować ani zwrócić, bez NPE")
    void newOrderWithoutPaymentDate() {
        O order = newOrder("ZAM-2", Status.NEW, null, null);
        LocalDateTime now = PAID_AT;
        assertFalse(assertDoesNotThrow(() -> canCancel(order, now, payments)));
        assertEquals("REJECTED", assertDoesNotThrow(() -> cancel(order, now, payments)));
        assertFalse(assertDoesNotThrow(() -> canRefund(order, now)));
        assertEquals(Status.NEW, statusOf(order));
    }

    @Test
    @DisplayName("wysłane zamówienie: odrzucone, bez zwrotu")
    void shippedOrderIsRejected() {
        O order = newOrder("ZAM-3", Status.PAID, PAID_AT, PAID_AT.plusDays(1));
        LocalDateTime now = PAID_AT.plusDays(2);
        assertFalse(canCancel(order, now, payments));
        assertEquals("REJECTED", cancel(order, now, payments));
        assertFalse(canRefund(order, now));
        assertEquals(List.of(), log.events());
    }

    /** Zapytanie nie zmienia stanu (CQS): łapie np. „zapamiętanie” decyzji albo zwrot w metodzie {@code is...}. */
    @Test
    @DisplayName("dwukrotne zapytanie daje ten sam wynik i nie ma skutków ubocznych")
    void queryHasNoSideEffects() {
        O order = paid();
        LocalDateTime now = PAID_AT.plusDays(3);
        assertTrue(canCancel(order, now, payments));
        assertTrue(canCancel(order, now, payments));
        assertEquals(Status.PAID, statusOf(order));
        assertEquals(List.of(), log.events());
    }
}

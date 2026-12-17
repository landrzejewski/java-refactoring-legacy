package pl.training.exercises.m9.ex03_billing_events.solution.billing;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Skrzynka nadawcza. W bazie to tabela rozliczeń zapisywana w tej samej transakcji co opłacenie faktury,
 * więc zdarzenie nie może zginąć, nawet gdy odbiorcy chwilowo nie działają.
 */
final class Outbox {

    private final Deque<InvoicePaid> pending = new ArrayDeque<>();

    void add(InvoicePaid event) {
        pending.addLast(event);
    }

    InvoicePaid next() {
        return pending.peekFirst();
    }

    void markDelivered(InvoicePaid event) {
        pending.remove(event);
    }
}

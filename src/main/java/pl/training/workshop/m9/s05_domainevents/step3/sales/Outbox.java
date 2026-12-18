package pl.training.workshop.m9.s05_domainevents.step3.sales;

import java.util.ArrayList;
import java.util.List;

/** Skrzynka nadawcza, bez zmian względem kroku 2. */
public final class Outbox {
    private final List<TicketsPaid> pending = new ArrayList<>();

    void add(TicketsPaid event) {
        pending.add(event);
    }

    /** Najstarsze niedostarczone zdarzenie albo null. */
    public TicketsPaid next() {
        return pending.isEmpty() ? null : pending.getFirst();
    }

    public void markDelivered(TicketsPaid event) {
        pending.remove(event);
    }
}

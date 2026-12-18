package pl.training.workshop.m9.s05_domainevents.step3.notifications;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s05_domainevents.step3.events.ProcessedEvents;
import pl.training.workshop.m9.s05_domainevents.step3.sales.TicketsPaid;

/** Krok 3: odbiorca idempotentny. Klient nie dostanie dwóch takich samych maili. */
public final class Notifications {
    private final List<String> mails = new ArrayList<>();
    private final ProcessedEvents processed = new ProcessedEvents();

    public void on(TicketsPaid event) {
        if (processed.contains(event.bookingId())) {
            return;
        }
        mails.add(event.email() + ": bilety " + event.bookingId());
        processed.add(event.bookingId());
    }

    public List<String> mails() {
        return List.copyOf(mails);
    }
}

package pl.training.workshop.m9.s05_domainevents.step1.notifications;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s05_domainevents.step1.sales.TicketsPaid;

/** Krok 1: odbiorca zdarzenia {@code TicketsPaid}. */
public final class Notifications {
    private final List<String> mails = new ArrayList<>();

    public void on(TicketsPaid event) {
        mails.add(event.email() + ": bilety " + event.bookingId());
    }

    public List<String> mails() {
        return List.copyOf(mails);
    }
}

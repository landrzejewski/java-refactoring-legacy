package pl.training.workshop.m9.s05_domainevents.step2.notifications;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s05_domainevents.step2.sales.TicketsPaid;

/** Krok 2: bez zmian. Po powtórce wyśle drugi taki sam mail. */
public final class Notifications {
    private final List<String> mails = new ArrayList<>();

    public void on(TicketsPaid event) {
        mails.add(event.email() + ": bilety " + event.bookingId());
    }

    public List<String> mails() {
        return List.copyOf(mails);
    }
}

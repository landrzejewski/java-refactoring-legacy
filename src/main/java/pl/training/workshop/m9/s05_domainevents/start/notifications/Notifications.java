package pl.training.workshop.m9.s05_domainevents.start.notifications;

import java.util.ArrayList;
import java.util.List;

/** Powiadomienia: zapisują wysłane maile. Wołane wprost ze sprzedaży. */
public final class Notifications {
    private final List<String> mails = new ArrayList<>();

    public void ticketsPaid(String email, String bookingId) {
        mails.add(email + ": bilety " + bookingId);
    }

    public List<String> mails() {
        return List.copyOf(mails);
    }
}

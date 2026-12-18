package pl.training.workshop.m7.s10_booleanparameter.start;

import java.util.Objects;

/**
 * Klient 1: aplikacja mobilna - zawsze kupuje online, okulary zawsze wypożycza w kinie.
 *
 * W wywołaniu book(..., true, false) dwie gołe wartości logiczne nic nie mówią czytelnikowi.
 */
public final class MobileApp {
    private final TicketService tickets;

    public MobileApp(TicketService tickets) {
        this.tickets = Objects.requireNonNull(tickets, "tickets");
    }

    public String buy(String title, String format, int seats) {
        return tickets.book(title, format, seats, true, false);
    }
}

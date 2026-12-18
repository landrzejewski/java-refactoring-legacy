package pl.training.workshop.m7.s10_booleanparameter.step2;

import java.util.Objects;

/**
 * Klient 1 (jeszcze niezmigrowany): aplikacja mobilna, zawsze online, okulary z kina.
 *
 * Woła przestarzałe book(..., true, false), więc kompilator zgłasza ostrzeżenie [deprecation].
 * Lista takich ostrzeżeń to lista klientów do migracji w kroku 3.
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

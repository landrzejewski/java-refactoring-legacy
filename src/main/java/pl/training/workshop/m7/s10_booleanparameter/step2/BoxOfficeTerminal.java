package pl.training.workshop.m7.s10_booleanparameter.step2;

import java.util.Objects;

/**
 * Klient 2 (jeszcze niezmigrowany): terminal w kasie.
 *
 * Woła przestarzałe book(...), więc kompilator zgłasza ostrzeżenie [deprecation].
 * customerHasGlasses to dana z formularza, nie flaga sterująca - nie każdy boolean jest zapachem.
 */
public final class BoxOfficeTerminal {
    private final TicketService tickets;

    public BoxOfficeTerminal(TicketService tickets) {
        this.tickets = Objects.requireNonNull(tickets, "tickets");
    }

    public String sell(String title, String format, int seats, boolean customerHasGlasses) {
        return tickets.book(title, format, seats, false, customerHasGlasses);
    }
}

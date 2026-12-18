package pl.training.workshop.m7.s10_booleanparameter.start;

import java.util.Objects;

/**
 * Klient 2: terminal w kasie - zawsze sprzedaje w kasie.
 *
 * customerHasGlasses to dana z formularza kasjera, a nie flaga sterująca: opisuje klienta,
 * a nie wybiera algorytm. Taki boolean może zostać booleanem na granicy systemu.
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

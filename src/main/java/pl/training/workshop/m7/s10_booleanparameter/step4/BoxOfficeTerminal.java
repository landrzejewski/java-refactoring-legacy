package pl.training.workshop.m7.s10_booleanparameter.step4;

import java.util.Objects;

/**
 * Klient 2 zmigrowany w kroku 3: woła bookAtBoxOffice(...).
 *
 * customerHasGlasses zostaje booleanem, bo to dana z formularza. Tłumaczymy ją na Glasses
 * w jednym miejscu, na granicy, przez którą dane wchodzą do systemu.
 */
public final class BoxOfficeTerminal {
    private final TicketService tickets;

    public BoxOfficeTerminal(TicketService tickets) {
        this.tickets = Objects.requireNonNull(tickets, "tickets");
    }

    public String sell(String title, String format, int seats, boolean customerHasGlasses) {
        Glasses glasses = customerHasGlasses ? Glasses.OWN : Glasses.RENTED;
        return tickets.bookAtBoxOffice(title, format, seats, glasses);
    }
}

package pl.training.workshop.m6.s07_decorator.start;

import pl.training.workshop.m6.s07_decorator.TicketOrder;

/**
 * Start: jedyne miejsce, w którym powstaje bilet. Test woła tylko {@link #assemble}.
 *
 * <p>Dziś to jedna linia, ale to tu można później decydować, z jakich części składa się
 * bilet. Zwracany typ to konkretna klasa {@link Ticket}, więc klienci zależą od implementacji.
 */
public final class TicketAssembler {
    public Ticket assemble(TicketOrder order) {
        return new Ticket(order);
    }
}

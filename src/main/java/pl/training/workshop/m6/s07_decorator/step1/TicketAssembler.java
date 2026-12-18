package pl.training.workshop.m6.s07_decorator.step1;

import pl.training.workshop.m6.s07_decorator.TicketOrder;

/**
 * Krok 1: assembler zwraca interfejs {@link PricedTicket} zamiast klasy {@link Ticket}.
 *
 * <p>Dzięki temu w kolejnych krokach może zwrócić udekorowany obiekt, a klienci tego nie zauważą.
 */
public final class TicketAssembler {
    public PricedTicket assemble(TicketOrder order) {
        return new Ticket(order);
    }
}

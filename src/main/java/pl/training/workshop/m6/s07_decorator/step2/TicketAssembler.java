package pl.training.workshop.m6.s07_decorator.step2;

import pl.training.workshop.m6.s07_decorator.TicketOrder;

/**
 * Krok 2: assembler składa łańcuch: rdzeń, a na zewnątrz opcjonalne ubezpieczenie.
 *
 * <p>Tu, a nie w kliencie, zapada decyzja, czy owinąć bilet. Flaga z zamówienia zamienia się
 * na obecność dekoratora w łańcuchu.
 */
public final class TicketAssembler {
    public PricedTicket assemble(TicketOrder order) {
        PricedTicket ticket = new Ticket(order);
        if (order.insurance()) { // zamiast flagi w rdzeniu: dodatkowa warstwa
            ticket = new Insurance(ticket);
        }
        return ticket;
    }
}

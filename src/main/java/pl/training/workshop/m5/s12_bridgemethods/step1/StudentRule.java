package pl.training.workshop.m5.s12_bridgemethods.step1;

import pl.training.workshop.shared.Money;
import pl.training.workshop.m5.s12_bridgemethods.StudentTicket;

/**
 * Krok 1 sceny s12: reguła implementuje {@code PriceRule<StudentTicket>}.
 *
 * Treść {@code apply} bez zmian. W pliku {@code .class} są teraz dwie metody {@code apply}: ta
 * z kodu i bridge {@code apply(Ticket)}.
 */
public final class StudentRule implements PriceRule<StudentTicket> {
    @Override
    public Money apply(StudentTicket ticket) {
        return ticket.basePrice().minus(ticket.basePrice().percent(25));
    }
}

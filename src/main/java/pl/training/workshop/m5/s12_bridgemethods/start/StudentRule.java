package pl.training.workshop.m5.s12_bridgemethods.start;

import pl.training.workshop.shared.Money;
import pl.training.workshop.m5.s12_bridgemethods.StudentTicket;

/**
 * Stan wyjściowy sceny s12: reguła ceny biletu studenckiego (25% zniżki).
 *
 * Też bez wspólnego typu. Dwie klasy reguł mają metodę o tym samym kształcie, ale kontrakt istnieje
 * tylko w głowie autora rejestru.
 */
public final class StudentRule {
    public Money apply(StudentTicket ticket) {
        return ticket.basePrice().minus(ticket.basePrice().percent(25));
    }
}

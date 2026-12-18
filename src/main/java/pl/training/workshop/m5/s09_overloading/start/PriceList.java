package pl.training.workshop.m5.s09_overloading.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s09: cennik z dwoma przeciążeniami {@code price}.
 *
 * Pułapka 1 sceny: przeciążenie wybiera kompilator, raz, według typu deklarowanego argumentu, i zapisuje
 * ten wybór w pliku {@code .class} klienta. Dopóki klient miał {@code List<StudentTicket>}, wybierał
 * {@code price(StudentTicket)}. Po przejściu na {@code List<Ticket>} ten sam tekst {@code price(ticket)}
 * wybiera {@code price(Ticket)}, więc student płaci pełną cenę.
 *
 * Gdzie patrzeć: kto powinien wiedzieć o zniżce, bilet czy cennik? Który mechanizm wybiera
 * implementację według klasy obiektu w czasie działania?
 */
public final class PriceList {
    public Money price(Ticket ticket) {
        return ticket.basePrice();
    }

    // wybierane tylko wtedy, gdy argument ma typ DEKLAROWANY StudentTicket
    public Money price(StudentTicket ticket) {
        return ticket.basePrice().minus(ticket.basePrice().percent(25));
    }
}

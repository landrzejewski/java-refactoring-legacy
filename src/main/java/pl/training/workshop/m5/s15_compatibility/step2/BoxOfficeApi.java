package pl.training.workshop.m5.s15_compatibility.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2 sceny s15: bez zmian w kodzie. {@code quote(StudentTicket)} woła odziedziczone {@code price()}.
 */
public final class BoxOfficeApi {
    public Money quote(StudentTicket ticket) {
        return ticket.price();
    }
}

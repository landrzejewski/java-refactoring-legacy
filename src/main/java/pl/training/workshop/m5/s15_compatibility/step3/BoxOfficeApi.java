package pl.training.workshop.m5.s15_compatibility.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3 sceny s15: Generalize Parameter Type (Change Signature), {@code quote} przyjmuje każdy {@code Ticket}.
 *
 * Zgodne źródłowo: kod klienta po rekompilacji działa, bo {@code StudentTicket} jest {@code Ticket}.
 * Niezgodne binarnie: deskryptor {@code quote(StudentTicket)} zniknął, więc wtyczka skompilowana wcześniej
 * dostanie {@code NoSuchMethodError}. Pełny build projektu tego nie pokaże, bo sprawdza tylko źródło.
 */
public final class BoxOfficeApi {
    // zmienione w kroku 3: nowy deskryptor, stary zniknął
    public Money quote(Ticket ticket) {
        return ticket.price();
    }
}

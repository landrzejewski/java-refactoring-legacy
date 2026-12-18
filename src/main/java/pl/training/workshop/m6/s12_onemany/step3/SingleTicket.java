package pl.training.workshop.m6.s12_onemany.step3;

import java.time.Duration;
import java.time.LocalDateTime;

import pl.training.workshop.m6.s12_onemany.TicketData;
import pl.training.workshop.shared.Money;

/**
 * Krok 3: liść Kompozytu - reguła zwrotu jednego biletu (przeniesiona z {@code ticketShare}).
 *
 * <p>{@code toHours()} obcina w dół: 23 godziny 59 minut to 23 godziny, czyli już 50%.
 * Dokładnie 24 godziny to jeszcze pełny zwrot. Obie granice sprawdza test równoważności.
 */
public record SingleTicket(TicketData ticket) implements Refundable {
    @Override
    public Money refundableAmount(LocalDateTime now) {
        if (!now.isBefore(ticket.showStart())) {
            return Money.ZERO;
        }
        if (Duration.between(now, ticket.showStart()).toHours() >= 24) {
            return ticket.price();
        }
        return ticket.price().percent(50);
    }
}

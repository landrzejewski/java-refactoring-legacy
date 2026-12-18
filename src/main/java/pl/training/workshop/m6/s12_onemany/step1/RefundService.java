package pl.training.workshop.m6.s12_onemany.step1;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import pl.training.workshop.m6.s12_onemany.TicketData;
import pl.training.workshop.shared.Money;

/**
 * Krok 1: Extract Method - reguła zwrotu jednego biletu w jednym miejscu, {@code ticketShare}.
 *
 * <p>Zmiana względem start: obie metody publiczne liczą udział biletu przez
 * {@code ticketShare}. Druga, inaczej zapisana kopia reguły zniknęła. To przygotowanie: zanim
 * wprowadzimy wzorzec, usuwamy duplikację, żeby liść Kompozytu dostał jedną, sprawdzoną regułę.
 *
 * <p>Bez zmian: wyniki dla granicy 24 godzin, biletu po starcie i listy (test równoważności).
 * Potrącenie {@code FEE} nadal jest w obu metodach publicznych, raz na wywołanie.
 *
 * <p>Zostaje na następny krok: dwie metody publiczne, czyli rozróżnienie "jeden lub wiele"
 * w API, i {@code if} w kliencie.
 */
public final class RefundService {
    private static final Money FEE = Money.of("3.00");

    public Money refund(TicketData ticket, LocalDateTime now) {
        return ticketShare(ticket, now).minus(FEE).max(Money.ZERO);
    }

    public Money refundAll(List<TicketData> tickets, LocalDateTime now) {
        Money total = Money.ZERO;
        for (TicketData ticket : tickets) {
            total = total.plus(ticketShare(ticket, now));
        }
        return total.minus(FEE).max(Money.ZERO);
    }

    // Wydzielone w tym kroku: kwota zwrotu jednego biletu przed potrąceniem.
    private static Money ticketShare(TicketData ticket, LocalDateTime now) {
        if (!now.isBefore(ticket.showStart())) {
            return Money.ZERO;
        }
        if (Duration.between(now, ticket.showStart()).toHours() >= 24) {
            return ticket.price();
        }
        return ticket.price().percent(50);
    }
}

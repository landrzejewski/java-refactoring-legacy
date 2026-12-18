package pl.training.workshop.m6.s12_onemany.start;

import java.time.LocalDateTime;
import java.util.List;

import pl.training.workshop.m6.s12_onemany.TicketData;
import pl.training.workshop.shared.Money;

/**
 * Start: klient - kasa zwrotów. Punkt wejścia testów w każdym kroku.
 *
 * <p>Klient sam rozróżnia jeden bilet i wiele biletów, bo serwis ma dwie metody. Ten
 * {@code if} nie wnosi żadnej reguły biznesowej, jest tylko skutkiem kształtu API.
 * Każdy kolejny klient serwisu musiałby go powtórzyć.
 */
public final class CancellationDesk {
    private final RefundService service = new RefundService();

    public Money refund(List<TicketData> tickets, LocalDateTime now) {
        if (tickets.size() == 1) { // wybór ścieżki API, a nie reguła biznesowa
            return service.refund(tickets.getFirst(), now);
        }
        return service.refundAll(tickets, now);
    }
}

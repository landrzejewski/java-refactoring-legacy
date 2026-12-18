package pl.training.workshop.m6.s12_onemany.step2;

import java.time.LocalDateTime;
import java.util.List;

import pl.training.workshop.m6.s12_onemany.TicketData;
import pl.training.workshop.shared.Money;

/**
 * Krok 2: klient przeniesiony na nowy kontrakt; rozróżnienie jeden/wiele jeszcze widać.
 *
 * <p>Klient woła już tylko {@code refund(Refundable)}, ale wciąż wybiera liść albo grupę po
 * rozmiarze listy. To stan przejściowy: zielony test pokazuje, że oba rodzaje elementów dają
 * ten sam wynik, więc w następnym kroku {@code if} można usunąć bez ryzyka.
 */
public final class CancellationDesk {
    private final RefundService service = new RefundService();

    public Money refund(List<TicketData> tickets, LocalDateTime now) {
        Refundable refundable = tickets.size() == 1
                ? new SingleTicket(tickets.getFirst())
                : TicketGroup.of(tickets);
        return service.refund(refundable, now);
    }
}

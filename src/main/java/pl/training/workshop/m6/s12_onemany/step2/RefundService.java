package pl.training.workshop.m6.s12_onemany.step2;

import java.time.LocalDateTime;
import java.util.List;

import pl.training.workshop.m6.s12_onemany.TicketData;
import pl.training.workshop.shared.Money;

/**
 * Krok 2: Replace One/Many Distinctions with Composite - jedna metoda {@code refund(Refundable)}.
 *
 * <p>Zmiana względem kroku 1: powstał wspólny kontrakt {@link Refundable} z liściem
 * {@link SingleTicket} (reguła z dawnego {@code ticketShare}) i kompozytem {@link TicketGroup}
 * (suma elementów). Serwis ma nową metodę, a stare {@code refund(TicketData, ...)}
 * i {@code refundAll} są cienkimi delegacjami oznaczonymi {@code @Deprecated}: tak przebiega
 * mechanika Kerievsky'ego - metoda "dla wielu" tworzy kompozyt i woła metodę "dla jednego".
 *
 * <p>Bez zmian: potrącenie jest w jednym miejscu i naliczane raz na wywołanie, także gdy
 * grupa zawiera inne grupy. Zostaje na następny krok: usunięcie starych metod.
 */
public final class RefundService {
    private static final Money FEE = Money.of("3.00");

    // Potrącenie zostaje tutaj, poza kompozytem: naliczane raz na zwrot, a nie raz na bilet.
    public Money refund(Refundable refundable, LocalDateTime now) {
        return refundable.refundableAmount(now).minus(FEE).max(Money.ZERO);
    }

    /** @deprecated użyj {@link #refund(Refundable, LocalDateTime)} z {@link SingleTicket}. */
    @Deprecated
    public Money refund(TicketData ticket, LocalDateTime now) {
        return refund(new SingleTicket(ticket), now);
    }

    /** @deprecated użyj {@link #refund(Refundable, LocalDateTime)} z {@link TicketGroup}. */
    @Deprecated
    public Money refundAll(List<TicketData> tickets, LocalDateTime now) {
        return refund(TicketGroup.of(tickets), now);
    }
}

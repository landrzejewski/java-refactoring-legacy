package pl.training.workshop.m6.s12_onemany.start;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import pl.training.workshop.m6.s12_onemany.TicketData;
import pl.training.workshop.shared.Money;

/**
 * Start: osobna obsługa jednego biletu i listy biletów - rozróżnienie "jeden lub wiele".
 *
 * <p>Reguła zwrotu jednego biletu: po rozpoczęciu seansu 0, co najmniej 24 godziny przed
 * seansem pełna cena, mniej niż 24 godziny przed seansem 50%. Od całej kwoty odejmujemy
 * potrącenie {@code FEE} 3.00, ale wynik nie schodzi poniżej 0.
 *
 * <p>Co boli w utrzymaniu:
 * <ul>
 *   <li>reguła jest zapisana dwa razy i za każdym razem inaczej: {@code refund} ma łańcuch
 *       {@code if/else}, a {@code refundAll} odwrócony warunek i operator {@code ?:}. Zmiana
 *       progu 24 godzin wymaga poprawki w dwóch miejscach, a pominięcie jednego nie zepsuje
 *       kompilacji;</li>
 *   <li>API ma dwie ścieżki dla tego samego pojęcia ("zwrot biletów"), więc każdy klient musi
 *       sam wybrać, którą metodę wywołać (patrz {@link CancellationDesk});</li>
 *   <li>potrącenie jest naliczane raz na wywołanie - to reguła biznesowa, której nie widać
 *       z nazw metod, a łatwo ją zgubić przy porządkach.</li>
 * </ul>
 */
public final class RefundService {
    private static final Money FEE = Money.of("3.00");

    public Money refund(TicketData ticket, LocalDateTime now) {
        Money amount;
        if (!now.isBefore(ticket.showStart())) {
            amount = Money.ZERO;
        } else if (Duration.between(now, ticket.showStart()).toHours() >= 24) {
            amount = ticket.price();
        } else {
            amount = ticket.price().percent(50);
        }
        return amount.minus(FEE).max(Money.ZERO);
    }

    // Ta sama reguła drugi raz, zapisana inaczej: odwrócony warunek i bilet po starcie pominięty.
    public Money refundAll(List<TicketData> tickets, LocalDateTime now) {
        Money total = Money.ZERO;
        for (TicketData ticket : tickets) {
            if (now.isBefore(ticket.showStart())) {
                long hours = Duration.between(now, ticket.showStart()).toHours();
                total = total.plus(hours >= 24 ? ticket.price() : ticket.price().percent(50));
            }
        }
        return total.minus(FEE).max(Money.ZERO); // potrącenie raz na całą listę, nie raz na bilet
    }
}

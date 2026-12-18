package pl.training.workshop.m5.s13_sealed.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s13: kalkulator zniżek.
 *
 * Co jest nie tak: łańcuch {@code instanceof} kończy się cichym {@code return 0}. Bilet normalny nie jest
 * wymieniony wprost, tylko "wpada" w wartość domyślną, razem z każdym typem, o którym kalkulator nie wie.
 *
 * Dlaczego to boli: nowy typ biletu (np. dziecięcy, 40%) skompiluje się bez słowa i dostanie 0% zniżki.
 * Błąd wyjdzie dopiero u klienta albo w raporcie finansowym.
 */
public final class PriceCalculator {
    public int discountPercent(Ticket ticket) {
        if (ticket instanceof StudentTicket) {
            return 25;
        } else if (ticket instanceof SeniorTicket) {
            return 30;
        }
        // pułapka: każdy nieznany typ biletu po cichu dostaje 0%
        return 0;
    }

    public Money price(Ticket ticket) {
        return ticket.basePrice().minus(ticket.basePrice().percent(discountPercent(ticket)));
    }
}

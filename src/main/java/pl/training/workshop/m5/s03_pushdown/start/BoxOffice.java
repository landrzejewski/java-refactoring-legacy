package pl.training.workshop.m5.s03_pushdown.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s03: klient sprzedaży.
 *
 * Pracuje na typie bazowym i sprawdza {@code instanceof}, zanim wywoła {@code upgradeToVip()}.
 * To drugi sygnał, że metoda jest za wysoko w hierarchii.
 */
public final class BoxOffice {
    public Money sell(String kind, Money basePrice, boolean vip) {
        Ticket ticket = "STUDENT".equals(kind)
                ? new StudentTicket(basePrice)
                : new StandardTicket(basePrice);
        // zapach: wywołanie metody bazy tylko po sprawdzeniu konkretnego typu
        if (vip && ticket instanceof StandardTicket) {
            ticket.upgradeToVip();
        }
        return ticket.price();
    }
}

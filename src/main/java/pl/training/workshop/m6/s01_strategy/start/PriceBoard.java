package pl.training.workshop.m6.s01_strategy.start;

import pl.training.workshop.m6.s01_strategy.PriceRequest;
import pl.training.workshop.shared.Money;

/**
 * Start: klient cennika - kasa wycenia bilet według programu zniżek z konfiguracji kina.
 * Jedno współdzielone {@link TicketPricer} obsługuje każdy program, bo nazwa programu
 * przychodzi w każdym wywołaniu jako zwykły parametr {@code String}.
 */
public final class PriceBoard {
    private final TicketPricer pricer = new TicketPricer();

    public Money priceFor(PriceRequest request) {
        return pricer.price(request.base(), request.ticketType(), request.program());
    }
}

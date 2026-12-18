package pl.training.workshop.m8.s03_parallelrun.start;

import pl.training.workshop.m8.s03_parallelrun.TicketQuery;
import pl.training.workshop.shared.Money;

/**
 * Start: usługa korzysta tylko ze starego kalkulatora. {@link CandidatePriceCalculator} leży obok
 * nieużywany.
 * <p>
 * Dlaczego to boli: jedyne opcje to "włączyć i zobaczyć" (klienci dostaną nieznane różnice)
 * albo wieczne testy ręczne (nikt nie sprawdzi wszystkich kombinacji). Brakuje sposobu, żeby
 * zobaczyć, jak kandydat liczy na prawdziwym ruchu, zanim jego wynik dotrze do klienta.
 */
public final class PriceService {
    private final LegacyPriceCalculator legacy = new LegacyPriceCalculator();

    public Money price(TicketQuery query) {
        return legacy.price(query);
    }
}

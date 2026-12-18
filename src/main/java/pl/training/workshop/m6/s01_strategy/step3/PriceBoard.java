package pl.training.workshop.m6.s01_strategy.step3;

import pl.training.workshop.m6.s01_strategy.PriceRequest;
import pl.training.workshop.shared.Money;

/**
 * Krok 3: klient składa kontekst ze strategią (Change Signature na {@code TicketPricer.price}).
 *
 * <p>Najpierw {@link DiscountPrograms#forName} wybiera strategię, potem powstaje {@link TicketPricer}
 * i dopiero on sprawdza cenę. Ta kolejność to świadoma zmiana zachowania: nieznany program zgłasza się
 * teraz przed ujemną ceną (test {@code choosingInConstructorMovesTheUnknownProgramErrorEarlier}).
 */
public final class PriceBoard {
    public Money priceFor(PriceRequest request) {
        // wybór strategii zapada przed walidacją ceny - inna kolejność błędów niż w start
        return new TicketPricer(DiscountPrograms.forName(request.program()))
                .price(request.base(), request.ticketType());
    }
}

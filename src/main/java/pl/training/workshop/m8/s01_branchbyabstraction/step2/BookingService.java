package pl.training.workshop.m8.s01_branchbyabstraction.step2;

import pl.training.workshop.m8.s01_branchbyabstraction.BookingRequest;

/**
 * Krok 2: Extract Interface + wstrzyknięcie przez konstruktor. Klient zależy już tylko od
 * {@link TicketPricing}, a nie od konkretnego cennika.
 * <p>
 * Co się zmieniło: pole ma typ abstrakcji, a konstruktor bez parametrów podstawia
 * {@link LegacyTicketPricing}, więc kod wywołujący niczego nie zauważa. Formatowanie kwoty
 * przejął {@code Money.toString()}. Co bez zmian: tekst potwierdzenia.
 * <p>
 * To nadal czysta refaktoryzacja, więc można ją od razu zintegrować z główną gałęzią.
 * Następny krok dołoży drugą implementację za tą samą abstrakcją.
 */
public final class BookingService {
    private final TicketPricing pricing;

    public BookingService() {
        this(new LegacyTicketPricing());
    }

    public BookingService(TicketPricing pricing) {
        this.pricing = pricing;
    }

    public String confirm(BookingRequest request) {
        return request.screening().title() + ": " + String.join(",", request.seats())
                + " - do zaplaty " + pricing.total(request);
    }
}

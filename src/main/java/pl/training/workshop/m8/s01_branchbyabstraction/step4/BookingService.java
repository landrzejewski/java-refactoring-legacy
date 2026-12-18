package pl.training.workshop.m8.s01_branchbyabstraction.step4;

import pl.training.workshop.m8.s01_branchbyabstraction.BookingRequest;

/**
 * Krok 4: usunięcie starej ścieżki (Safe Delete). Po okresie obserwacji w trybie MODERN kasujemy
 * {@code LegacyTicketPricing} i {@code PricingMode}.
 * <p>
 * Co się zmieniło: konstruktor bez parametrów tworzy {@link ModernTicketPricing}, a konstruktor
 * z przełącznikiem zniknął. Co zostaje: abstrakcja {@link TicketPricing} i konstruktor, który ją
 * przyjmuje - to wygodny szew dla testów i dla kolejnej wymiany.
 * <p>
 * Migracja jest zamknięta dopiero teraz. Przełącznik, który zostałby w kodzie "na wszelki wypadek",
 * byłby nowym legacy: martwą gałęzią, której nikt nie odważy się usunąć.
 */
public final class BookingService {
    private final TicketPricing pricing;

    public BookingService() {
        this(new ModernTicketPricing());
    }

    public BookingService(TicketPricing pricing) {
        this.pricing = pricing;
    }

    public String confirm(BookingRequest request) {
        return request.screening().title() + ": " + String.join(",", request.seats())
                + " - do zaplaty " + pricing.total(request);
    }
}

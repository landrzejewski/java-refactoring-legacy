package pl.training.workshop.m8.s01_branchbyabstraction.step3;

import pl.training.workshop.m8.s01_branchbyabstraction.BookingRequest;

/**
 * Krok 3: nowa implementacja obok starej i przełącznik w jednym miejscu.
 * <p>
 * Co się zmieniło: konstruktor {@code BookingService(PricingMode)} wybiera implementację - to
 * jedyne miejsce w kodzie, które zna obie. Domyślnie {@code LEGACY}, więc samo wdrożenie nowego
 * kodu niczego nie przełącza, dopiero konfiguracja ({@code MODERN}). Co bez zmian: {@code confirm}.
 * <p>
 * To już migracja, a nie refaktoryzacja: przełącznik zmienia zachowanie, więc potrzebuje
 * właściciela, testu kontraktu dla obu gałęzi i terminu usunięcia (krok 4).
 */
public final class BookingService {
    private final TicketPricing pricing;

    public BookingService() {
        this(PricingMode.LEGACY);
    }

    public BookingService(PricingMode mode) {
        this(switch (mode) {
            case LEGACY -> new LegacyTicketPricing();
            case MODERN -> new ModernTicketPricing();
        });
    }

    public BookingService(TicketPricing pricing) {
        this.pricing = pricing;
    }

    public String confirm(BookingRequest request) {
        return request.screening().title() + ": " + String.join(",", request.seats())
                + " - do zaplaty " + pricing.total(request);
    }
}

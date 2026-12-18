package pl.training.workshop.m8.s01_branchbyabstraction.step1;

import java.util.Locale;

import pl.training.workshop.m8.s01_branchbyabstraction.BookingRequest;

/**
 * Krok 1: Extract Method + Move Method. Blok liczący cenę wyjechał z {@code confirm} do metody
 * {@code total} w nowej klasie {@link LegacyTicketPricing}.
 * <p>
 * Co się zmieniło: {@code confirm} pyta pole {@code pricing} o kwotę i zajmuje się już tylko tekstem
 * potwierdzenia. Co bez zmian: wynik co do znaku, także zaokrąglenia double.
 * <p>
 * Koszt: klient nadal zna konkretną klasę starego cennika, więc wymiana wciąż wymaga edycji tej
 * klasy. Następny krok wstawi między nich abstrakcję.
 */
public final class BookingService {
    private final LegacyTicketPricing pricing = new LegacyTicketPricing();

    public String confirm(BookingRequest request) {
        double total = pricing.total(request);
        return request.screening().title() + ": " + String.join(",", request.seats())
                + " - do zaplaty " + String.format(Locale.ROOT, "%.2f", total);
    }
}

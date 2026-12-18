package pl.training.workshop.m8.s02_stranglerfig.step2;

import java.util.Map;

import pl.training.workshop.m8.s02_stranglerfig.BookingLedger;
import pl.training.workshop.m8.s02_stranglerfig.CinemaApi;

/**
 * Krok 2: przejęcie pierwszej ścieżki - rezerwacje obsługuje nowy {@link BookingModule},
 * raport nadal legacy.
 * <p>
 * Co się zmieniło: fasada tworzy oba komponenty na tej samej bazie i kieruje {@code book} do
 * pola {@code bookings}; {@link #routes()} pokazuje nowy podział. Co bez zmian: odpowiedzi dla
 * klientów i format wierszy w bazie.
 * <p>
 * Koszt: system jest teraz hybrydą. Działa tylko dlatego, że nowy moduł zapisuje dane w tym
 * samym formacie co legacy, więc stary raport widzi nowe rezerwacje. Następny krok przejmie raport.
 */
public final class CinemaFacade implements CinemaApi {
    private final LegacyCinema legacy;
    private final BookingModule bookings;

    public CinemaFacade(BookingLedger ledger) {
        this.legacy = new LegacyCinema(ledger);
        this.bookings = new BookingModule(ledger);
    }

    @Override
    public String book(String email, String title, int format, int tickets, boolean web) {
        return bookings.book(email, title, format, tickets, web); // przejęte w tym kroku
    }

    @Override
    public String report() {
        return legacy.report();
    }

    /** Żywa dokumentacja routingu: kto obsługuje którą operację. */
    public Map<String, String> routes() {
        return Map.of("book", "new", "report", "legacy");
    }
}

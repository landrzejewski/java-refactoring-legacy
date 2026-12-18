package pl.training.workshop.m8.s02_stranglerfig.step1;

import java.util.Map;

import pl.training.workshop.m8.s02_stranglerfig.BookingLedger;
import pl.training.workshop.m8.s02_stranglerfig.CinemaApi;

/**
 * Krok 1: punkt przechwycenia - fasada 1:1 (Delegate Methods). Każde wywołanie trafia do starego
 * systemu bez własnej logiki.
 * <p>
 * Co się zmieniło: klienci tworzą {@code CinemaFacade} zamiast {@code LegacyCinema}.
 * Co bez zmian: wyniki obu operacji i zapisy w bazie. Zysk: od teraz istnieje jedno miejsce,
 * w którym można przekierować pojedynczą operację, a {@link #routes()} mówi, kto co obsługuje.
 * <p>
 * Fasada ma tylko kierować ruchem. Gdyby zaczęła liczyć ceny albo poprawiać dane, powstałby
 * trzeci system do utrzymania.
 */
public final class CinemaFacade implements CinemaApi {
    private final LegacyCinema legacy;

    public CinemaFacade(BookingLedger ledger) {
        this.legacy = new LegacyCinema(ledger);
    }

    @Override
    public String book(String email, String title, int format, int tickets, boolean web) {
        return legacy.book(email, title, format, tickets, web);
    }

    @Override
    public String report() {
        return legacy.report();
    }

    /** Żywa dokumentacja routingu: kto obsługuje którą operację. */
    public Map<String, String> routes() {
        return Map.of("book", "legacy", "report", "legacy");
    }
}

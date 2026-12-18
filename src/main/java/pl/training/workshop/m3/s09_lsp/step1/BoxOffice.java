package pl.training.workshop.m3.s09_lsp.step1;

/**
 * Klient zapisu: kasa. Ufa kontraktowi {@code Hall.reserve}: po rezerwacji liczba wolnych miejsc
 * maleje o 1. W kroku 1 bez zmian.
 */
public final class BoxOffice {
    public String sell(Hall hall, int seat) {
        hall.reserve(seat);
        return "sprzedano miejsce " + seat + ", wolnych: " + hall.freeSeats();
    }
}

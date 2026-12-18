package pl.training.workshop.m3.s09_lsp.start;

/**
 * Klient zapisu: kasa. Ufa kontraktowi {@code Hall.reserve}: po rezerwacji liczba wolnych miejsc
 * maleje o 1. Nie sprawdza, jaką klasę dostała, i nie powinna musieć.
 */
public final class BoxOffice {
    public String sell(Hall hall, int seat) {
        hall.reserve(seat);
        return "sprzedano miejsce " + seat + ", wolnych: " + hall.freeSeats();
    }
}

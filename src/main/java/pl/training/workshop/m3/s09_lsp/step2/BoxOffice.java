package pl.training.workshop.m3.s09_lsp.step2;

/**
 * Klient zapisu: kasa. Ufa kontraktowi {@code Hall.reserve} i od kroku 2 nie da się jej podać sali
 * archiwalnej: {@code ReadOnlyHall} nie jest już {@code Hall}, więc taki kod się nie skompiluje.
 */
public final class BoxOffice {
    public String sell(Hall hall, int seat) {
        hall.reserve(seat);
        return "sprzedano miejsce " + seat + ", wolnych: " + hall.freeSeats();
    }
}

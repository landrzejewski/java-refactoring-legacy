package pl.training.workshop.m4.s07_movemethod.step1;

import java.util.ArrayList;
import java.util.List;

/**
 * Krok 1: Move Method (F6) screeningLine do Screening, z nową nazwą headline (⇧F6).
 *
 * <p>Co się zmieniło: metoda używała wyłącznie danych seansu, więc jej właścicielem jest Screening.
 * Parametr s zniknął, bo jego rolę przejął sam obiekt, a lokalna zmienna format to teraz formatName,
 * żeby nie myliła się z polem. print woła {@code booking.screening().headline()}.
 * Bez zmian: wydruk. Co zostaje: remainingSeats (krok 2).
 */
public final class BookingPrinter {
    public String print(Booking booking) {
        return "Rezerwacja " + booking.id() + "\n"
                + booking.screening().headline() + "\n"
                + "Miejsce: " + booking.seat() + "\n"
                + "Pozostale wolne: " + remainingSeats(booking.screening(), booking.seat()) + "\n";
    }

    private List<Integer> remainingSeats(Screening s, Integer seat) {
        List<Integer> free = new ArrayList<>(s.freeSeats());
        free.remove(seat); // Integer: remove(Object), czyli usuń miejsce o tym numerze
        return free;
    }
}

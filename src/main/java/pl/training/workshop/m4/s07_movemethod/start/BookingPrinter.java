package pl.training.workshop.m4.s07_movemethod.start;

import java.util.ArrayList;
import java.util.List;

/**
 * Start: wydruk rezerwacji dla klienta.
 *
 * <p>Co boli: klasa wie o seansie więcej niż sam seans. Formatowanie opisu seansu i liczenie wolnych
 * miejsc mieszkają tutaj, a Screening to sam worek danych. Każda klasa, która chce opisać seans,
 * musi albo zależeć od drukarki rezerwacji, albo skopiować ten kod.
 *
 * <p>Na co patrzeć: dla każdej metody sprawdź, z danych której klasy korzysta (zapach Feature Envy,
 * slajd 4.5). Metoda, która składa wynik z kilku obiektów, to co innego niż metoda, która czyta
 * tylko jeden obiekt. Uważaj na typy parametrów: {@code List<Integer>} ma dwie metody remove.
 */
public final class BookingPrinter {
    public String print(Booking booking) {
        return "Rezerwacja " + booking.id() + "\n"
                + screeningLine(booking.screening()) + "\n"
                + "Miejsce: " + booking.seat() + "\n"
                + "Pozostale wolne: " + remainingSeats(booking.screening(), booking.seat()) + "\n";
    }

    private String screeningLine(Screening s) {
        String format = switch (s.format()) {
            case 3 -> "IMAX";
            case 2 -> "3D";
            default -> "2D";
        };
        return s.title() + " (" + format + "), sala " + s.hall() + ", "
                + s.start().toLocalDate() + " " + s.start().toLocalTime();
    }

    private List<Integer> remainingSeats(Screening s, Integer seat) {
        List<Integer> free = new ArrayList<>(s.freeSeats());
        free.remove(seat); // Integer: remove(Object), czyli usuń miejsce o tym numerze
        return free;
    }
}

package pl.training.workshop.m3.s12_cleanarchitecture.step4.app;

import java.math.BigDecimal;

/**
 * Przypadek użycia w pakiecie {@code app} (od kroku 3, Move Class). Zależy tylko od własnych portów
 * {@link ReservationStore} i {@link BookingNotifier}, nie importuje niczego z {@code adapter} ani
 * mechanizmów świata zewnętrznego. Pilnuje tego {@code S12DependencyRuleTest}.
 * <p>Protokół efektów jest jawny: najpierw zapis, potem powiadomienie. Błąd zapisu oznacza brak
 * powiadomienia. Ta kolejność nie daje atomowości: w systemie rozproszonym potrzebny byłby outbox
 * transakcyjny.
 */
public final class BookSeats {
    private final ReservationStore store;
    private final BookingNotifier notifier;

    public BookSeats(ReservationStore store, BookingNotifier notifier) {
        this.store = store;
        this.notifier = notifier;
    }

    public Booking execute(BookSeatsCommand command) {
        if (command.rows().isEmpty()) {
            throw new IllegalArgumentException("brak miejsc");
        }
        NewReservation reservation = new NewReservation(
                command.email(), command.format(), command.rows().size(), price(command));
        String id = store.save(reservation); // wyjątek tutaj: brak powiadomienia
        notifier.reservationCreated(id, reservation);
        return new Booking(id, reservation.total());
    }

    private BigDecimal price(BookSeatsCommand command) {
        BigDecimal base = switch (command.format()) {
            case "IMAX" -> new BigDecimal("40.00");
            case "3D" -> new BigDecimal("32.00");
            default -> new BigDecimal("25.00");
        };
        BigDecimal total = new BigDecimal("0.00");
        for (int row : command.rows()) {
            total = total.add(base);
            if (row >= 10) {
                total = total.add(new BigDecimal("10.00"));
            }
        }
        return total;
    }
}

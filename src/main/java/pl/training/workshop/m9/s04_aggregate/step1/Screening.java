package pl.training.workshop.m9.s04_aggregate.step1;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Krok 1: korzeń agregatu i jedyna droga do zmiany miejsc. Reguły są w jednym miejscu, a {@code reserve} najpierw
 * sprawdza wszystko, potem zmienia, więc albo wykonuje całą zmianę, albo rzuca wyjątek i niczego nie zmienia.
 *
 * <p>Encapsulate Collection: gettery żywych kolekcji zniknęły, {@code takenSeats} oddaje kopię. Na zewnątrz są tylko
 * operacje dziedzinowe: zarezerwuj, anuluj, odczytaj.
 */
public final class Screening {
    private static final int ROWS = 3;
    private static final int SEATS_PER_ROW = 4;
    private static final int LIMIT_PER_CUSTOMER = 6;

    private final Set<String> taken = new TreeSet<>();
    private final List<Reservation> reservations = new ArrayList<>();

    public Reservation reserve(String id, String customer, List<String> seats) {
        for (String seat : seats) {
            if (!exists(seat)) {
                throw new ReservationRefused("no such seat " + seat);
            }
            if (taken.contains(seat)) {
                throw new ReservationRefused("seat taken " + seat);
            }
        }
        if (seatsOf(customer) + seats.size() > LIMIT_PER_CUSTOMER) {
            throw new ReservationRefused("limit " + LIMIT_PER_CUSTOMER + " seats");
        }
        // zmiana dopiero po sprawdzeniu wszystkich reguł, więc nie ma czego wycofywać
        taken.addAll(seats);
        Reservation reservation = new Reservation(id, this, customer, List.copyOf(seats));
        reservations.add(reservation);
        return reservation;
    }

    public void cancel(String reservationId) {
        Reservation reservation = reservations.stream()
                .filter(candidate -> candidate.id().equals(reservationId))
                .findFirst()
                .orElseThrow(() -> new ReservationRefused("no reservation " + reservationId));
        taken.removeAll(reservation.seats());
        reservations.remove(reservation);
    }

    public List<String> takenSeats() {
        return List.copyOf(taken);
    }

    private static boolean exists(String seat) {
        return seat.charAt(0) - 'A' < SEATS_PER_ROW && Integer.parseInt(seat.substring(1)) <= ROWS;
    }

    private int seatsOf(String customer) {
        return reservations.stream()
                .filter(reservation -> reservation.customer().equals(customer))
                .mapToInt(reservation -> reservation.seats().size())
                .sum();
    }
}

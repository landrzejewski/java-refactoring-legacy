package pl.training.workshop.m9.s04_aggregate.step2;

import java.util.List;

import pl.training.workshop.m9.s04_aggregate.CinemaApi;

/**
 * Krok 2: jeden graf obiektów rozpada się na dwa małe agregaty połączone identyfikatorem: {@code Screening}
 * (kto zajmuje które miejsce) i {@code Reservation} (dane rezerwacji). Każdy ma własne repozytorium, które jak
 * baza danych oddaje kopię i zapisuje całość.
 *
 * <p>Co zostaje: repozytorium nie wykrywa, że ktoś zmienił seans między odczytem a zapisem. Wygrywa ostatni zapis,
 * co pokazuje S04ConcurrencyTest.step2LosesTheFirstReservation. Naprawa w kroku 3.
 */
public final class CinemaApp implements CinemaApi {
    private static final String SCREENING = "S1";

    private final ScreeningRepository screenings = new ScreeningRepository();
    private final ReservationRepository reservations = new ReservationRepository();
    private int sequence = 1;

    @Override
    public String boxOffice(String customer, List<String> seats) {
        return reserve(customer, seats);
    }

    @Override
    public String web(String customer, List<String> seats) {
        return reserve(customer, seats);
    }

    @Override
    public String cancel(String reservationId) {
        Reservation reservation = reservations.find(reservationId);
        if (reservation == null) {
            return "ERROR: no reservation " + reservationId;
        }
        Screening screening = screenings.find(reservation.screeningId());
        screening.release(reservation.seats());
        screenings.save(screening);
        reservations.delete(reservationId);
        return "CANCELLED " + reservationId;
    }

    @Override
    public List<String> takenSeats() {
        return screenings.find(SCREENING).takenSeats();
    }

    private String reserve(String customer, List<String> seats) {
        String id = "R" + sequence++;
        try {
            Screening screening = screenings.find(SCREENING);
            screening.occupy(customer, seats);
            screenings.save(screening);
        } catch (ReservationRefused refused) {
            return "ERROR: " + refused.getMessage();
        }
        // drugi agregat, osobny zapis: gdyby proces padł tutaj, zostałyby zajęte miejsca bez rezerwacji
        reservations.save(new Reservation(id, SCREENING, customer, List.copyOf(seats)));
        return id + " " + String.join(",", seats);
    }
}

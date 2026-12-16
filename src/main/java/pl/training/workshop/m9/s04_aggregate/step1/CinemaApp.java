package pl.training.workshop.m9.s04_aggregate.step1;

import java.util.List;

import pl.training.workshop.m9.s04_aggregate.CinemaApi;

/**
 * Krok 1: reguły z kasy, sklepu i anulowania są w jednej klasie Screening (korzeń agregatu).
 * Oba kanały tylko przekazują polecenie i tłumaczą odmowę na komunikat.
 */
public final class CinemaApp implements CinemaApi {
    private final Screening screening = new Screening();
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
        try {
            screening.cancel(reservationId);
            return "CANCELLED " + reservationId;
        } catch (ReservationRefused refused) {
            return "ERROR: " + refused.getMessage();
        }
    }

    @Override
    public List<String> takenSeats() {
        return screening.takenSeats();
    }

    private String reserve(String customer, List<String> seats) {
        try {
            Reservation reservation = screening.reserve("R" + sequence++, customer, seats);
            return reservation.id() + " " + String.join(",", reservation.seats());
        } catch (ReservationRefused refused) {
            return "ERROR: " + refused.getMessage();
        }
    }
}

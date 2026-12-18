package pl.training.workshop.m9.s04_aggregate.step1;

import java.util.List;

import pl.training.workshop.m9.s04_aggregate.CinemaApi;

/**
 * Krok 1: reguły z kasy, sklepu i anulowania są w jednej klasie {@code Screening}, korzeniu agregatu
 * (Move Method i Encapsulate Collection). Klasy {@code BoxOffice} i {@code WebShop} znikają, a oba kanały tylko
 * przekazują polecenie i tłumaczą odmowę na komunikat.
 *
 * <p>Co zostaje: {@code Reservation} nadal trzyma cały {@code Screening}, a seans listę rezerwacji. Graf obiektów
 * rozcina krok 2.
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

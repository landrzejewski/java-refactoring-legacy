package pl.training.workshop.m9.s04_aggregate.start;

import java.util.List;

import pl.training.workshop.m9.s04_aggregate.CinemaApi;

/**
 * Start: spójności miejsc pilnują trzy miejsca naraz: kasa, sklep i anulowanie w tej klasie, każde po swojemu.
 * {@code Screening} jest workiem na dane, a {@code Reservation} trzyma cały seans, więc wszystko jest jednym
 * grafem obiektów.
 *
 * <p>Gdzie patrzeć: porównaj {@code BoxOffice.reserve} z {@code WebShop.reserve} i zobacz, kto zmienia
 * {@code getTaken()} i {@code getReservations()}. Nowy kanał sprzedaży musiałby powtórzyć wszystkie reguły.
 */
public final class CinemaApp implements CinemaApi {
    private final Screening screening = new Screening();
    private final BoxOffice boxOffice = new BoxOffice(screening);
    private final WebShop webShop = new WebShop(screening);
    private int sequence = 1;

    @Override
    public String boxOffice(String customer, List<String> seats) {
        return boxOffice.reserve("R" + sequence++, customer, seats);
    }

    @Override
    public String web(String customer, List<String> seats) {
        return webShop.reserve("R" + sequence++, customer, seats);
    }

    @Override
    public String cancel(String reservationId) {
        for (Reservation reservation : screening.getReservations()) {
            if (reservation.id().equals(reservationId)) {
                // trzecie miejsce, które zmienia kolekcje seansu
                screening.getTaken().removeAll(reservation.seats());
                screening.getReservations().remove(reservation);
                return "CANCELLED " + reservationId;
            }
        }
        return "ERROR: no reservation " + reservationId;
    }

    @Override
    public List<String> takenSeats() {
        return List.copyOf(screening.getTaken());
    }
}

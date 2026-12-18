package pl.training.workshop.m9.s04_aggregate.step3;

import java.util.List;
import java.util.function.Consumer;

import pl.training.workshop.m9.s04_aggregate.CinemaApi;

/**
 * Krok 3 (rozwiązanie): jedna transakcja zmienia jeden agregat. Zapis seansu sprawdza wersję, a gdy ktoś nas
 * wyprzedził, {@code changeScreening} wczytuje seans ponownie i powtarza zmianę na świeżych danych (najwyżej
 * {@code MAX_ATTEMPTS} razy). Dopiero po zajęciu miejsc powstaje osobny agregat {@code Reservation}.
 *
 * <p>W tym jednowątkowym kodzie konflikt nie wystąpi. Odrzucony zapis pokazuje S04ConcurrencyTest na samym
 * repozytorium.
 */
public final class CinemaApp implements CinemaApi {
    private static final String SCREENING = "S1";
    private static final int MAX_ATTEMPTS = 3;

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
        changeScreening(reservation.screeningId(), screening -> screening.release(reservation.seats()));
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
            changeScreening(SCREENING, screening -> screening.occupy(customer, seats));
        } catch (ReservationRefused refused) {
            return "ERROR: " + refused.getMessage();
        }
        reservations.save(new Reservation(id, SCREENING, customer, List.copyOf(seats)));
        return id + " " + String.join(",", seats);
    }

    /** Transakcja na jednym agregacie: odczyt, zmiana, zapis. Po konflikcie decyzja zapada na świeżych danych. */
    private void changeScreening(String screeningId, Consumer<Screening> change) {
        for (int attempt = 1; ; attempt++) {
            Screening screening = screenings.find(screeningId);
            // reguły sprawdzane od nowa przy każdej próbie: druga osoba dostanie "seat taken"
            change.accept(screening);
            try {
                screenings.save(screening);
                return;
            } catch (ConcurrentChange conflict) {
                if (attempt == MAX_ATTEMPTS) {
                    throw conflict;
                }
            }
        }
    }
}

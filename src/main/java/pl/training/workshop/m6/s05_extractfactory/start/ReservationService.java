package pl.training.workshop.m6.s05_extractfactory.start;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import pl.training.workshop.m6.s05_extractfactory.Reservation;
import pl.training.workshop.shared.Money;

/**
 * Start: serwis rezerwacji, który robi dwie różne rzeczy.
 *
 * <p>Co jest nie tak:
 * <ul>
 *   <li>Właściwa odpowiedzialność serwisu to dostępność miejsc: czy miejsca są wolne i oznaczenie ich jako zajęte.
 *       Obok niej leży wiedza o budowie rezerwacji: numeracja z licznika, opłata online 2.00 za miejsce,
 *       termin ważności 15 minut. To dwa powody do zmiany w jednej klasie.</li>
 *   <li>Wiedza o budowie jest skopiowana w {@code reserve} i {@code reserveGroup}. Zmiana opłaty albo formatu
 *       numeru trzeba zrobić w dwóch miejscach, a kopie już się różnią (grupa nie sprawdza kanału).</li>
 *   <li>Numeracji, opłaty i terminu nie da się przetestować bez serwisu i jego stanu zajętości.</li>
 * </ul>
 *
 * <p>Na co patrzeć: kolejność efektów. Zajęte miejsce zgłasza się, zanim zostanie pobrany numer,
 * a nieznany kanał dopiero po pobraniu numeru, więc taki błąd "spala" numer. Miejsca są oznaczane
 * jako zajęte dopiero po zbudowaniu rezerwacji. Test {@code S05EquivalenceTest} pilnuje tej kolejności.
 */
public final class ReservationService {
    private final Clock clock;
    private final Set<String> takenSeats = new HashSet<>();
    private int sequence;

    public ReservationService(Clock clock) {
        this.clock = clock;
    }

    public Reservation reserve(String channel, String email, List<String> seats) {
        for (String seat : seats) {
            if (takenSeats.contains(seat)) {
                throw new IllegalStateException("seat taken: " + seat);
            }
        }
        sequence++; // numer pobrany PRZED walidacją kanału - błędny kanał "spala" numer
        String id = "R" + sequence;
        if (!channel.equals("ONLINE") && !channel.equals("BOX_OFFICE")) {
            throw new IllegalArgumentException("unknown channel: " + channel);
        }
        Money fee = channel.equals("ONLINE") ? Money.of("2.00").times(seats.size()) : Money.ZERO;
        LocalDateTime expiresAt = channel.equals("ONLINE")
                ? LocalDateTime.now(clock).plusMinutes(15)
                : null;
        Reservation reservation = new Reservation(id, channel, email, List.copyOf(seats), fee, expiresAt);
        takenSeats.addAll(seats); // dostępność miejsc - to jest właściwa praca serwisu
        return reservation;
    }

    public Reservation reserveGroup(String email, List<String> seats) {
        if (seats.size() < 10) {
            throw new IllegalArgumentException("group needs 10+ seats");
        }
        for (String seat : seats) {
            if (takenSeats.contains(seat)) {
                throw new IllegalStateException("seat taken: " + seat);
            }
        }
        sequence++; // kopia numeracji, opłaty i terminu z reserve
        String id = "R" + sequence;
        Money fee = Money.of("2.00").times(seats.size());
        LocalDateTime expiresAt = LocalDateTime.now(clock).plusMinutes(15);
        Reservation reservation = new Reservation(id, "ONLINE", email, List.copyOf(seats), fee, expiresAt);
        takenSeats.addAll(seats);
        return reservation;
    }
}

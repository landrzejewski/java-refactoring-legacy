package pl.training.workshop.m6.s05_extractfactory.step3;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import pl.training.workshop.m6.s05_extractfactory.Reservation;
import pl.training.workshop.shared.Money;

/**
 * Krok 3: fabryka bez zmian względem kroku 2 - zmienił się tylko sposób, w jaki trafia do serwisu.
 *
 * <p>To zwykła zależność przekazywana przez konstruktor, a nie globalny rejestr ani klasa ze statycznym
 * licznikiem. O tym, czy dwa serwisy dzielą numerację, decyduje kod, który je składa
 * (test {@code twoServicesSharingOneFactoryShareNumbering}).
 *
 * <p>Uwaga: licznik {@code sequence} nie jest bezpieczny dla wątków - tak samo jak w {@code start}.
 * Kiedy to przesada: fabryka, która woła jeden konstruktor bez żadnej reguły, jest zbędną warstwą.
 */
public final class ReservationFactory {
    private final Clock clock;
    private int sequence;

    public ReservationFactory(Clock clock) {
        this.clock = clock;
    }

    public Reservation create(String channel, String email, List<String> seats) {
        sequence++;
        String id = "R" + sequence;
        if (!channel.equals("ONLINE") && !channel.equals("BOX_OFFICE")) {
            throw new IllegalArgumentException("unknown channel: " + channel);
        }
        Money fee = channel.equals("ONLINE") ? Money.of("2.00").times(seats.size()) : Money.ZERO;
        LocalDateTime expiresAt = channel.equals("ONLINE")
                ? LocalDateTime.now(clock).plusMinutes(15)
                : null;
        return new Reservation(id, channel, email, List.copyOf(seats), fee, expiresAt);
    }
}

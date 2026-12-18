package pl.training.workshop.m6.s05_extractfactory.step2;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import pl.training.workshop.m6.s05_extractfactory.Reservation;
import pl.training.workshop.shared.Money;

/**
 * Krok 2: Extract Class (u Kerievsky'ego: Move Creation Knowledge to Factory) - cała wiedza o budowie
 * rezerwacji w jednej klasie: numeracja, opłata, termin ważności i walidacja kanału.
 *
 * <p>Metoda {@code newReservation} przeszła tu bez zmian jako {@code create}, razem z polami, których używa
 * ({@code clock}, {@code sequence}). Fabryka ma stan (licznik), więc nie jest zbiorem metod statycznych -
 * to zwykły obiekt, który można utworzyć w teście z dowolnym zegarem.
 */
public final class ReservationFactory {
    private final Clock clock;
    private int sequence;

    public ReservationFactory(Clock clock) {
        this.clock = clock;
    }

    public Reservation create(String channel, String email, List<String> seats) {
        sequence++; // kolejność bez zmian: numer przed walidacją kanału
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

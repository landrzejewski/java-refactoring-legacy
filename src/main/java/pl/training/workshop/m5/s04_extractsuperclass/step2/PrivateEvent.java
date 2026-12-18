package pl.training.workshop.m5.s04_extractsuperclass.step2;

import java.time.LocalDateTime;

/**
 * Krok 2 sceny s04: wynajem dołącza do {@link HallBooking}.
 *
 * Co się zmieniło: zduplikowane pola i akcesory zniknęły, konstruktor woła {@code super(...)}.
 * Co bez zmian: publiczny konstruktor i fabryka {@code rental(...)}. Konstruktory nie są dziedziczone,
 * więc każdą publiczną sygnaturę trzeba zachować świadomie.
 */
public final class PrivateEvent extends HallBooking {
    private final String client;

    public PrivateEvent(String client, String hall, LocalDateTime start, int minutes) {
        // zmienione w kroku 2: wspólne pola ustawia konstruktor nadklasy
        super(hall, start, minutes);
        this.client = client;
    }

    /** Fabryka: standardowy wynajem trwa 2 godziny. */
    public static PrivateEvent rental(String client, String hall, LocalDateTime start) {
        return new PrivateEvent(client, hall, start, 120);
    }

    public String client() {
        return client;
    }
}

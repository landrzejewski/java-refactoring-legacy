package pl.training.workshop.m5.s16_serializationproxy.step2;

/**
 * Krok 2 sceny s16: baza nie jest już {@code Serializable}.
 *
 * Formatem danych zarządza proxy serializacji w {@link StudentTicket}, więc przyszłe ruchy pól w tej
 * hierarchii (Pull Up, Push Down) nie zmienią postaci strumienia.
 */
public abstract class Ticket {
    private final String title;
    private final String seat;

    protected Ticket(String title, String seat) {
        this.title = title;
        this.seat = seat;
    }

    public String title() {
        return title;
    }

    public String seat() {
        return seat;
    }
}

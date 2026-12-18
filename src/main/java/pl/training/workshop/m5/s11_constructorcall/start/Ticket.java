package pl.training.workshop.m5.s11_constructorcall.start;

/**
 * Stan wyjściowy sceny s11: bilet, który zapamiętuje etykietę w konstruktorze.
 *
 * Co jest nie tak: konstruktor woła metodę nadpisywalną {@code describe()}. Obiekt podklasy powstaje
 * w ustalonej kolejności: najpierw konstruktor bazy, dopiero potem pola podklasy. Override wywołany
 * z konstruktora bazy widzi więc obiekt zbudowany w połowie.
 *
 * Dlaczego to boli: wynik trafia do pola {@code final}, więc błędna etykieta zostaje na zawsze.
 * Kompilator ostrzega przed tym tylko z opcją {@code javac -Xlint:this-escape} (domyślnie wyłączoną).
 *
 * Gdzie patrzeć: co widzi {@code VipTicket.describe()} w chwili tego wywołania?
 */
public class Ticket {
    private final String seat;
    private final String label;

    public Ticket(String seat) {
        this.seat = seat;
        // pułapka: wywołanie metody nadpisywalnej w konstruktorze (ostrzeżenie -Xlint:this-escape)
        this.label = describe();
    }

    protected String describe() {
        return "Miejsce " + seat;
    }

    public final String label() {
        return label;
    }
}

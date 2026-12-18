package pl.training.workshop.m5.s16_serializationproxy.step1;

import java.io.Serial;
import java.io.Serializable;

/**
 * Krok 1 sceny s16: Extract Superclass i Pull Up Field ({@code title}, {@code seat}).
 *
 * Poprawne dla kodu, groźne dla danych. Pola przeszły do segmentu strumienia należącego do poziomu
 * {@code Ticket}, a w starych bajtach takiego segmentu nie ma. Przy odczycie starych danych te pola
 * dostają wartość domyślną, czyli {@code null}, bez żadnego wyjątku.
 */
public abstract class Ticket implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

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

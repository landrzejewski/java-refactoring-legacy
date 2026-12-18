package pl.training.workshop.m3.s12_cleanarchitecture.step1;

import java.math.BigDecimal;

import pl.training.workshop.m3.s12_cleanarchitecture.Outbox;
import pl.training.workshop.m3.s12_cleanarchitecture.RowStore;

/**
 * Krok 1: Extract Class. Przypadek użycia "zarezerwuj miejsca" jako jawna orkiestracja jednego
 * celu: sprawdź, wyceń, zapisz, powiadom. Wejście ({@link BookSeatsCommand}) i wyjście
 * ({@link Booking}) to proste rekordy. Walidacja "brak miejsc" przeszła tu z kontrolera jako
 * {@link IllegalArgumentException}.
 * <p>Co zostaje na krok 2: przypadek użycia wciąż zna mechanizmy. Buduje wiersz {@code Object[]} dla
 * {@link RowStore} i zna temat komunikatu w {@link Outbox}.
 */
public final class BookSeats {
    private final RowStore db;
    private final Outbox outbox;

    public BookSeats(RowStore db, Outbox outbox) {
        this.db = db;
        this.outbox = outbox;
    }

    public Booking execute(BookSeatsCommand command) {
        if (command.rows().isEmpty()) {
            throw new IllegalArgumentException("brak miejsc");
        }
        BigDecimal total = price(command);
        String id = db.insert( // wciąż kolumny tabeli w przypadku użycia
                new Object[] {command.email(), command.format(), command.rows().size(), total});
        outbox.publish("reservation-created", id + ";" + command.email() + ";" + total);
        return new Booking(id, total);
    }

    private BigDecimal price(BookSeatsCommand command) {
        BigDecimal base = switch (command.format()) {
            case "IMAX" -> new BigDecimal("40.00");
            case "3D" -> new BigDecimal("32.00");
            default -> new BigDecimal("25.00");
        };
        BigDecimal total = new BigDecimal("0.00");
        for (int row : command.rows()) {
            total = total.add(base);
            if (row >= 10) {
                total = total.add(new BigDecimal("10.00"));
            }
        }
        return total;
    }
}

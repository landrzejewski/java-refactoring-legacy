package pl.training.workshop.m8.s10_expandcontract.step3;

import java.math.BigDecimal;
import java.util.Arrays;

import pl.training.workshop.m8.s10_expandcontract.Booking;
import pl.training.workshop.shared.Money;

/**
 * Krok 3 (bez zmian): stary format wiersza - nadal zapisywany, a backfill czyta z niego stare
 * wiersze, żeby dopisać im nowy format. Ostatni krok, w którym ta klasa jest potrzebna.
 */
public final class CsvBookingFormat {
    private CsvBookingFormat() {
    }

    public static String write(Booking booking) {
        return booking.id() + ";" + booking.email() + ";" + String.join(",", booking.seats())
                + ";" + booking.total();
    }

    public static Booking read(String line) {
        String[] parts = line.split(";");
        return new Booking(parts[0], parts[1], Arrays.asList(parts[2].split(",")),
                new Money(new BigDecimal(parts[3])));
    }
}

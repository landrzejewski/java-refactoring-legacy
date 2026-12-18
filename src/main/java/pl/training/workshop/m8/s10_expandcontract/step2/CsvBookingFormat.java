package pl.training.workshop.m8.s10_expandcontract.step2;

import java.math.BigDecimal;
import java.util.Arrays;

import pl.training.workshop.m8.s10_expandcontract.Booking;
import pl.training.workshop.shared.Money;

/**
 * Krok 2 (bez zmian): stary format wiersza - nadal zapisywany (wycofanie) i czytany jako fallback
 * dla wierszy sprzed kroku 1.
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

package pl.training.workshop.m9.s02_tableownership.start.reporting;

import pl.training.workshop.m9.s02_tableownership.Database;
import pl.training.workshop.m9.s02_tableownership.Database.Row;

/**
 * Raport przychodu. Czyta tabelę sprzedaży wprost, więc zna nazwy jej kolumn i wartość statusu {@code "PAID"}.
 * Zmiana kolumny albo nowy status opłaconej rezerwacji w sprzedaży po cichu zepsuje raport.
 */
public final class Reports {
    private final Database database;

    public Reports(Database database) {
        this.database = database;
    }

    public String revenue() {
        int count = 0;
        int sum = 0;
        for (Row booking : database.table("bookings").all()) {
            if ("PAID".equals(booking.text("status"))) {
                count++;
                sum += booking.number("amount");
            }
        }
        return count + " paid, revenue " + sum;
    }
}

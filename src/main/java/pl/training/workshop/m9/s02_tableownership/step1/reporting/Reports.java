package pl.training.workshop.m9.s02_tableownership.step1.reporting;

import pl.training.workshop.m9.s02_tableownership.Database;
import pl.training.workshop.m9.s02_tableownership.Database.Row;

/** Krok 1: bez zmian. Raport nadal czyta cudzą tabelę i zna jej kolumny. */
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

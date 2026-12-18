package pl.training.workshop.m9.s02_tableownership.step1.loyalty;

import pl.training.workshop.m9.s02_tableownership.Database;
import pl.training.workshop.m9.s02_tableownership.Database.Row;

/**
 * Krok 1: jedyny moduł, który zna tabelę {@code loyalty_points} i reguły punktów. Operacje {@code award}
 * i {@code spendForFreeTicket} mówią, co ma się stać. {@code payWithPoints} przeszło do sprzedaży (Move Method),
 * bo to sprzedaż odpowiada za status rezerwacji.
 */
public final class Loyalty {
    private static final int FREE_TICKET = 10;

    private final Database database;

    public Loyalty(Database database) {
        this.database = database;
    }

    public int points(String email) {
        return account(email).number("points");
    }

    public void award(String email, int spent) {
        account(email).set("points", points(email) + spent / 10);
    }

    /** Pobiera punkty za darmowy bilet. Zwraca false i niczego nie zmienia, gdy jest ich za mało. */
    public boolean spendForFreeTicket(String email) {
        if (points(email) < FREE_TICKET) {
            return false;
        }
        account(email).set("points", points(email) - FREE_TICKET);
        return true;
    }

    private Row account(String email) {
        return database.table("loyalty_points").findOrCreate(email);
    }
}

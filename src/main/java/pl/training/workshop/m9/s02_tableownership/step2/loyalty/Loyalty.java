package pl.training.workshop.m9.s02_tableownership.step2.loyalty;

import pl.training.workshop.m9.s02_tableownership.Database;
import pl.training.workshop.m9.s02_tableownership.Database.Row;

/** Jedyny moduł, który zna tabelę loyalty_points i reguły naliczania punktów. */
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

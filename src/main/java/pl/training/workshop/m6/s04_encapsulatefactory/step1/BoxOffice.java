package pl.training.workshop.m6.s04_encapsulatefactory.step1;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m6.s04_encapsulatefactory.step1.tickets.Ticket;
import pl.training.workshop.m6.s04_encapsulatefactory.step1.tickets.Tickets;
import pl.training.workshop.shared.Money;

/**
 * Krok 1: każde {@code new} na klasie biletu zastąpione wywołaniem metody tworzącej z {@link Tickets}.
 *
 * <p>Co się zmieniło: importy klas konkretnych zniknęły, klient zna tylko {@link Ticket} i {@link Tickets}.
 * Co bez zmian: obie kopie reguły VIP - klient nadal sam decyduje, który bilet chce. To zostaje na krok 2.
 */
public final class BoxOffice {
    public Ticket sell(String title, Money base, int row) {
        if (row >= 10) {
            return Tickets.vip(title, base, row);
        }
        return Tickets.standard(title, base, row);
    }

    public List<Ticket> sellAll(String title, Money base, List<Integer> rows) {
        List<Ticket> tickets = new ArrayList<>();
        for (int row : rows) {
            tickets.add(row >= 10 ? Tickets.vip(title, base, row) : Tickets.standard(title, base, row));
        }
        return tickets;
    }
}

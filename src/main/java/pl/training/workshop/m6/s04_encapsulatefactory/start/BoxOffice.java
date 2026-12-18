package pl.training.workshop.m6.s04_encapsulatefactory.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m6.s04_encapsulatefactory.start.tickets.StandardTicket;
import pl.training.workshop.m6.s04_encapsulatefactory.start.tickets.Ticket;
import pl.training.workshop.m6.s04_encapsulatefactory.start.tickets.VipTicket;
import pl.training.workshop.shared.Money;

/**
 * Start: kasa sprzedaje bilety i sama decyduje, który bilet utworzyć.
 *
 * <p>Co jest nie tak (Kerievsky: Indecent Exposure, nieprzyzwoite ujawnienie):
 * <ul>
 *   <li>Klient importuje klasy konkretne {@code StandardTicket} i {@code VipTicket} i woła ich konstruktory,
 *       choć do pracy potrzebuje tylko interfejsu {@code Ticket}.</li>
 *   <li>Reguła "rząd 10 i dalej to VIP" jest zapisana dwa razy: w {@code sell} i w {@code sellAll}.
 *       Zmiana progu wymaga znalezienia obu miejsc.</li>
 *   <li>Nowy rodzaj biletu (np. miejsce dla osoby na wózku) zmienia każdego klienta, który tworzy bilety.</li>
 * </ul>
 *
 * <p>Na co patrzeć: wszystkie {@code new} na klasach biletów poza ich pakietem oraz granica progu
 * (rząd 9 zwykły, rząd 10 VIP), której pilnuje test równoważności.
 */
public final class BoxOffice {
    public Ticket sell(String title, Money base, int row) {
        if (row >= 10) { // reguła VIP, pierwsza kopia
            return new VipTicket(title, base, row);
        }
        return new StandardTicket(title, base, row);
    }

    public List<Ticket> sellAll(String title, Money base, List<Integer> rows) {
        List<Ticket> tickets = new ArrayList<>();
        for (int row : rows) {
            tickets.add(row >= 10 // ta sama reguła VIP, druga kopia
                    ? new VipTicket(title, base, row)
                    : new StandardTicket(title, base, row));
        }
        return tickets;
    }
}

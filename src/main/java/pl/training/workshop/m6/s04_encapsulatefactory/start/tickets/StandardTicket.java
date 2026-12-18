package pl.training.workshop.m6.s04_encapsulatefactory.start.tickets;

import pl.training.workshop.shared.Money;

/**
 * Start: bilet na zwykłe miejsce, cena równa cenie bazowej. Klasa i konstruktor są publiczne,
 * więc każdy klient może (i musi) zrobić {@code new}, żeby dostać bilet.
 */
public final class StandardTicket implements Ticket {
    private final String title;
    private final Money base;
    private final int row;

    public StandardTicket(String title, Money base, int row) {
        this.title = title;
        this.base = base;
        this.row = row;
    }

    @Override
    public Money price() {
        return base;
    }

    @Override
    public String describe() {
        return title + " r" + row + " " + price();
    }
}

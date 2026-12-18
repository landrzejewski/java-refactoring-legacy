package pl.training.workshop.m6.s04_encapsulatefactory.step1.tickets;

import pl.training.workshop.shared.Money;

/**
 * Krok 1: bez zmian względem {@code start}. Klasa i konstruktor wciąż są publiczne - widoczność
 * ograniczamy dopiero w kroku 3, gdy żaden klient spoza pakietu już ich nie używa.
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

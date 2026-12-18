package pl.training.workshop.m6.s04_encapsulatefactory.step3.tickets;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: bilet na zwykłe miejsce, teraz klasa pakietowa z pakietowym konstruktorem.
 *
 * <p>Jedyna zmiana względem kroku 2 to usunięte dwa słowa {@code public}: poza pakietem {@code tickets}
 * tej klasy nie da się już ani utworzyć, ani zaimportować. Pola, metody i zachowanie zostają te same.
 */
final class StandardTicket implements Ticket {
    private final String title;
    private final Money base;
    private final int row;

    StandardTicket(String title, Money base, int row) {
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

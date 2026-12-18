package pl.training.workshop.m6.s04_encapsulatefactory.step3.tickets;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: bilet na miejsce VIP (+10.00), teraz klasa pakietowa z pakietowym konstruktorem.
 * Jedyna zmiana względem kroku 2 to usunięte modyfikatory {@code public}.
 */
final class VipTicket implements Ticket {
    private final String title;
    private final Money base;
    private final int row;

    VipTicket(String title, Money base, int row) {
        this.title = title;
        this.base = base;
        this.row = row;
    }

    @Override
    public Money price() {
        return base.plus(Money.of("10.00"));
    }

    @Override
    public String describe() {
        return title + " r" + row + " VIP " + price();
    }
}

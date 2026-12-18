package pl.training.workshop.m6.s04_encapsulatefactory.step1.tickets;

import pl.training.workshop.shared.Money;

/**
 * Krok 1: fabryka z metodami tworzącymi (Creation Method) - jedna metoda na klasę biletu.
 *
 * <p>Metody zwracają typ {@link Ticket}, a nie klasę konkretną, więc klient przestaje od niej zależeć.
 * Na tym etapie to tylko nazwane konstruktory: nie ma tu jeszcze żadnej reguły.
 * Fabryka, która na stałe zostałaby w tej postaci, byłaby zbędną warstwą - sens ma dopiero z krokiem 2.
 */
public final class Tickets {
    private Tickets() {
    }

    public static Ticket standard(String title, Money base, int row) {
        return new StandardTicket(title, base, row);
    }

    public static Ticket vip(String title, Money base, int row) {
        return new VipTicket(title, base, row);
    }
}

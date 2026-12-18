package pl.training.workshop.m5.s09_overloading.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s09: bilet po Extract Superclass (wcześniej bilet normalny i studencki nie miały
 * wspólnej bazy).
 *
 * Pułapka 2 sceny: {@code equals(Ticket)} ma inny typ parametru niż {@code Object.equals(Object)}, więc
 * jest przeciążeniem, a nie nadpisaniem. Wywołanie {@code a.equals(b)} na zmiennych typu {@code Ticket}
 * działa, ale {@code List.contains}, {@code HashSet} i {@code HashMap} wołają {@code equals(Object)}
 * i porównują tożsamość obiektów.
 *
 * Gdzie patrzeć: czego brakuje nad tą metodą, żeby kompilator wykrył pomyłkę?
 */
public class Ticket {
    private final String title;
    private final Money basePrice;

    public Ticket(String title, Money basePrice) {
        this.title = title;
        this.basePrice = basePrice;
    }

    public String title() {
        return title;
    }

    public Money basePrice() {
        return basePrice;
    }

    // pułapka: przeciążenie equals, kolekcje go nie wywołają
    public boolean equals(Ticket other) {
        return title.equals(other.title) && basePrice.equals(other.basePrice);
    }
}

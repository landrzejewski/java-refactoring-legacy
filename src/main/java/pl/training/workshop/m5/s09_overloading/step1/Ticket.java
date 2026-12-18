package pl.training.workshop.m5.s09_overloading.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1 sceny s09: Replace Overloading with Overriding (rodzina Replace Conditional with Polymorphism).
 *
 * Co się zmieniło: bilet sam podaje swoją zniżkę metodą instancji {@code discountPercent()}, domyślnie 0.
 * JVM wybiera implementację według klasy obiektu, nawet gdy zmienna ma typ {@code Ticket}.
 *
 * Co bez zmian: błędne {@code equals(Ticket)}, nim zajmuje się krok 2. Zmiana zachowania (zamierzona):
 * student w {@code List<Ticket>} dostaje wreszcie zniżkę.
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

    // dodane w kroku 1: punkt rozszerzenia wybierany dynamicznie
    public int discountPercent() {
        return 0;
    }

    // pułapka equals(Ticket) jeszcze zostaje (krok 2)
    public boolean equals(Ticket other) {
        return title.equals(other.title) && basePrice.equals(other.basePrice);
    }
}

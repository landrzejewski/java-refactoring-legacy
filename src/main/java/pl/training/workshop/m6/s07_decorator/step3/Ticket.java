package pl.training.workshop.m6.s07_decorator.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: Komponent konkretny (Concrete Component) - czysty rdzeń biletu.
 *
 * <p>Co się zmieniło: zniknęły ostatnie flagi ({@code vip}, {@code glasses}) i konstruktor
 * przyjmujący {@code TicketOrder}. Rdzeń wie tylko to, co ma każdy bilet: tytuł, format i cenę
 * bazową. Klasa stała się rekordem, bo nie ma już logiki poza zwróceniem swoich danych.
 */
public record Ticket(String title, String format, Money base) implements PricedTicket {
    @Override
    public Money price() {
        return base;
    }

    @Override
    public String description() {
        return title + " " + format;
    }
}

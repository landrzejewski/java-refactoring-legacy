package pl.training.workshop.m6.s04_encapsulatefactory.step1.tickets;

import pl.training.workshop.shared.Money;

/** Krok 1: bez zmian - wspólny kontrakt biletu; metody tworzące w {@link Tickets} zwracają właśnie ten typ. */
public interface Ticket {
    Money price();

    String describe();
}

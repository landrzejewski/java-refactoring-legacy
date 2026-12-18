package pl.training.workshop.m6.s04_encapsulatefactory.step2.tickets;

import pl.training.workshop.shared.Money;

/** Krok 2: bez zmian - wspólny kontrakt biletu, jedyny typ, którego klient potrzebuje. */
public interface Ticket {
    Money price();

    String describe();
}

package pl.training.workshop.m6.s04_encapsulatefactory.start.tickets;

import pl.training.workshop.shared.Money;

/**
 * Start: wspólny kontrakt biletu - jedyny typ, którego klient naprawdę potrzebuje. {@code BoxOffice}
 * zwraca już {@code Ticket}, ale do jego utworzenia wciąż sięga po klasy konkretne.
 */
public interface Ticket {
    Money price();

    String describe();
}

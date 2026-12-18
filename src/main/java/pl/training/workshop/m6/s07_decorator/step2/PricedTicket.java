package pl.training.workshop.m6.s07_decorator.step2;

import pl.training.workshop.shared.Money;

/** Krok 2: bez zmian - Komponent: wspólny kontrakt rdzenia i dekoratorów (cena i opis). */
public interface PricedTicket {
    Money price();

    String description();
}

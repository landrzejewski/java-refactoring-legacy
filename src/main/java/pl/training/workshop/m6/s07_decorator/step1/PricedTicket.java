package pl.training.workshop.m6.s07_decorator.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1: Extract Interface - rola Komponentu (Component) we wzorcu Dekorator.
 *
 * <p>Interfejs ma tylko dwie metody, na które wpływają dodatki: cenę i opis. Im węższy
 * kontrakt, tym mniej metod musi przekazywać dalej każdy przyszły dekorator.
 */
public interface PricedTicket {
    Money price();

    String description();
}

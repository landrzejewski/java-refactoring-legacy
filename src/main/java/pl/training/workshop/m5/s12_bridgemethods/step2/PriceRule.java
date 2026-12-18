package pl.training.workshop.m5.s12_bridgemethods.step2;

import pl.training.workshop.shared.Money;
import pl.training.workshop.m5.s12_bridgemethods.Ticket;

/**
 * Krok 2 sceny s12 (rozwiązanie): jawny kontrakt zamiast refleksji.
 *
 * Co się zmieniło: {@code ticketType()} mówi wprost, jaki bilet obsługuje reguła. Rejestr nie musi już
 * zgadywać typu z sygnatury metody, więc metody syntetyczne przestają mieć znaczenie. To nie jest
 * nazwana refaktoryzacja z katalogu Fowlera, tylko świadome zastąpienie ukrytego kontraktu jawnym.
 */
public interface PriceRule<T extends Ticket> {
    // dodane w kroku 2: typ biletu podany wprost
    Class<T> ticketType();

    Money apply(T ticket);
}

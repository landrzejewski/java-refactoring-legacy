package pl.training.workshop.m6.s01_strategy.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1 (Extract Interface): kontrakt strategii w roli <b>Strategy</b> - ile zniżki należy się
 * dla ceny bazowej i typu biletu.
 *
 * <p>Interfejs powstaje pierwszy, zanim pojawi się jakakolwiek klasa strategii. Zwraca wysokość zniżki,
 * a nie cenę końcową: odejmowanie i walidacja ceny zostają w kontekście ({@link TicketPricer}),
 * więc żadna strategia nie musi ich powtarzać. Jedna metoda abstrakcyjna oznacza, że strategię
 * można zapisać lambdą - z tego korzysta ten krok i test {@code S01SolutionTest}.
 */
@FunctionalInterface
public interface DiscountPolicy {
    Money discount(Money base, String ticketType);
}

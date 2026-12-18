package pl.training.workshop.m6.s01_strategy.step3;

import java.util.Objects;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: kontekst (rola <b>Context</b>) dostaje strategię w konstruktorze i nie zna już nazw programów.
 *
 * <p>Co się zmieniło: pole {@code policy} i konstruktor; {@code price} traci parametr {@code program}
 * (Change Signature), a metoda {@code policyFor} przeniosła się do {@link DiscountPrograms}.
 * Została tylko wspólna walidacja ceny i odejmowanie zniżki.
 *
 * <p>Koszt: wybór w konstruktorze ustala strategię na cały czas życia obiektu i przesuwa moment błędu.
 * Nieznany program zgłasza się teraz przy tworzeniu kontekstu, czyli przed sprawdzeniem ceny.
 * To zmiana zachowania wymagająca zgody, a nie efekt uboczny "za darmo".
 *
 * <p>Kiedy to przesada: przy dwóch stabilnych programach użytych w jednym miejscu czytelny {@code switch}
 * jest tańszy niż interfejs i trzy klasy. Strategia opłaca się, gdy programy przybywają, są testowane osobno
 * albo dostarczane z zewnątrz (konfiguracja, lambda w teście).
 */
public final class TicketPricer {
    private final DiscountPolicy policy;

    public TicketPricer(DiscountPolicy policy) {
        this.policy = Objects.requireNonNull(policy, "policy");
    }

    public Money price(Money base, String ticketType) {
        if (base.compareTo(Money.ZERO) < 0) {
            throw new IllegalArgumentException("base price must not be negative");
        }
        return base.minus(policy.discount(base, ticketType));
    }
}

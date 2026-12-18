package pl.training.workshop.m6.s02_polymorphism.step1;

import pl.training.workshop.m6.s02_polymorphism.MembershipType;

/**
 * Krok 1: hierarchia typów odpowiadająca rodzajom (slajd 6.2, mechanika, punkt 1). Na razie bez reguł:
 * serwisy nadal sprawdzają {@link #type()}, więc zachowanie nie może się zmienić.
 *
 * <p>{@code sealed} zamyka zbiór rodzajów: kompilator zna wszystkie implementacje.
 */
public sealed interface Membership permits Basic, Plus, Business {
    String customerId();

    /** Tymczasowo, dla serwisów, które jeszcze sprawdzają rodzaj. Zniknie w ostatnim kroku. */
    MembershipType type();
}

package pl.training.workshop.m6.s07_decorator.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2: Move Embellishment to Decorator dla pierwszego dodatku - rola Dekoratora.
 *
 * <p>Dekorator ma ten sam kontrakt co rdzeń, trzyma referencję do owijanego obiektu
 * ({@code inner}), przekazuje mu wywołanie i dokłada swoją część: +4.00 do ceny i
 * " +ubezpieczenie" na końcu opisu.
 *
 * <p>Dlaczego zaczynamy od ubezpieczenia: dekorator dopisuje się na końcu opisu obiektu,
 * który owija. Ubezpieczenie jest w opisie ostatnie, więc owinięcie rdzenia (który nadal
 * drukuje VIP i okulary) daje ten sam tekst co w start. Zaczęcie od VIP zmieniłoby kolejność.
 */
public record Insurance(PricedTicket inner) implements PricedTicket {
    @Override
    public Money price() {
        return inner.price().plus(Money.of("4.00"));
    }

    @Override
    public String description() {
        return inner.description() + " +ubezpieczenie";
    }
}

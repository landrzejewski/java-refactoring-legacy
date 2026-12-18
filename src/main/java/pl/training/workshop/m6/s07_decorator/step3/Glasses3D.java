package pl.training.workshop.m6.s07_decorator.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: okulary 3D jako Dekorator (+3.00, " +okulary 3D").
 *
 * <p>Dekorator nie sprawdza formatu ani tego, czy klient ma własne okulary. Ta decyzja
 * zostaje w {@link TicketAssembler}: dekorator dokłada dodatek, a nie decyduje, czy się należy.
 */
public record Glasses3D(PricedTicket inner) implements PricedTicket {
    @Override
    public Money price() {
        return inner.price().plus(Money.of("3.00"));
    }

    @Override
    public String description() {
        return inner.description() + " +okulary 3D";
    }
}

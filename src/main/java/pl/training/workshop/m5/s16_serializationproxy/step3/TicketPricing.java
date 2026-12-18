package pl.training.workshop.m5.s16_serializationproxy.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3 sceny s16 (rozwiązanie): serwis implementuje {@link Pricing} i może zostać {@code final}.
 *
 * Proxy JDK opakowuje interfejs, więc nie potrzebuje podklasy. Uwaga: wywołanie innej metody na
 * {@code this} wewnątrz tej klasy i tak omija proxy (self-invocation), także po Extract Interface.
 */
public final class TicketPricing implements Pricing {
    @Override
    public Money studentPrice(Money basePrice) {
        return basePrice.minus(basePrice.percent(25));
    }
}

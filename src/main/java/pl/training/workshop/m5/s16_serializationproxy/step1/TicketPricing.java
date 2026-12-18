package pl.training.workshop.m5.s16_serializationproxy.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1 sceny s16: bez zmian. Nadal {@code final} i bez interfejsu (krok 3).
 */
public final class TicketPricing {
    public Money studentPrice(Money basePrice) {
        return basePrice.minus(basePrice.percent(25));
    }
}

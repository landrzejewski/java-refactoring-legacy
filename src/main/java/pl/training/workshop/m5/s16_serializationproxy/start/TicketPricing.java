package pl.training.workshop.m5.s16_serializationproxy.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s16: serwis cenowy, klasa {@code final} bez interfejsu.
 *
 * Co jest nie tak: {@code java.lang.reflect.Proxy} umie opakować tylko interfejsy, a proxy klasowe
 * (CGLIB, ByteBuddy, używane przez Spring AOP i Hibernate) tworzy podklasę, więc nie ruszy klasy ani
 * metody {@code final}. Audyt, transakcje czy cache z adnotacji po cichu by tu nie zadziałały.
 *
 * Gdzie patrzeć: czego potrzebuje kontener, żeby opakować ten serwis bez usuwania {@code final}?
 */
public final class TicketPricing {
    public Money studentPrice(Money basePrice) {
        return basePrice.minus(basePrice.percent(25));
    }
}

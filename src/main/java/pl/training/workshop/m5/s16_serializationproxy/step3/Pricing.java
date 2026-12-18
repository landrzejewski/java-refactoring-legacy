package pl.training.workshop.m5.s16_serializationproxy.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3 sceny s16: Extract Interface dla integracji.
 *
 * Rola serwisu cenowego, którą kontener DI może opakować dynamicznym proxy ({@code java.lang.reflect.Proxy}),
 * np. audytem wywołań, bez dziedziczenia po implementacji.
 */
public interface Pricing {
    Money studentPrice(Money basePrice);
}

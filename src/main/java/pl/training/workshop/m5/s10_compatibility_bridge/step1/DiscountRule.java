package pl.training.workshop.m5.s10_compatibility_bridge.step1;

import pl.training.workshop.m5.s10_compatibility_bridge.Order;

/**
 * Krok 1: jawny kontrakt reguły - obsługiwany typ zamówienia podaje sama reguła, a nie zgaduje go refleksja
 * z listy metod pliku klasy (slajd „Metody pomostowe i refleksja”: „trwałym rozwiązaniem jest jawny kontrakt”).
 */
public interface DiscountRule {
    Class<? extends Order> supportedType();
}

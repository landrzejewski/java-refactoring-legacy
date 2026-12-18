package pl.training.workshop.m8.s04_adr_living_docs.step4.pricing;

/**
 * Interfejs słuchacza zmian cen. Należy do cennika (ADR-0001): to cennik mówi, co ogłasza, a inne moduły
 * się pod to podpinają. Dzięki temu zależność biegnie {@code notification -> pricing}, a nie odwrotnie.
 */
public interface PriceListener {
    void priceChanged(PriceChanged event);
}

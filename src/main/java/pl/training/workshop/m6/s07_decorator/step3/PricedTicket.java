package pl.training.workshop.m6.s07_decorator.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: bez zmian - Komponent (Component): wspólny kontrakt rdzenia i dekoratorów.
 *
 * <p>Nie ma tu metody w rodzaju {@code isVip()}. Gdy ktoś zapyta „czy bilet jest VIP?”,
 * trzeba będzie dodać jawne API (np. listę cech), bo {@code instanceof VipSeat} widzi tylko
 * zewnętrzną warstwę.
 */
public interface PricedTicket {
    Money price();

    String description();
}

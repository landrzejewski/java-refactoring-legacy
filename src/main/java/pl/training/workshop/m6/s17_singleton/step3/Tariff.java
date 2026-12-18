package pl.training.workshop.m6.s17_singleton.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: Extract Interface - kontrakt cennika wydzielony z {@link PriceList}.
 *
 * <p>Klient ({@link TicketDesk}) zależy od tego interfejsu, a nie od singletona. Interfejs ma
 * jedną metodę, więc test może podać cennik jako lambdę ({@code format -> Money.of("19.00")}).
 */
@FunctionalInterface
public interface Tariff {
    Money basePrice(String format);
}

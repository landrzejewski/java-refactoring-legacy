package pl.training.workshop.m6.s01_strategy.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2: strategia konkretna programu STANDARD - gałąź {@code switch} po typie biletu przeniesiona
 * z {@code TicketPricer} bez zmian (te same procenty, ten sam wyjątek dla nieznanego typu).
 * Klasa nie ma pól, więc jedną instancję można bezpiecznie współdzielić między wywołaniami i wątkami.
 */
public final class StandardDiscount implements DiscountPolicy {
    @Override
    public Money discount(Money base, String ticketType) {
        int percent = switch (ticketType) {
            case "N" -> 0;
            case "S" -> 25;
            case "E" -> 30;
            case "C" -> 40;
            default -> throw new IllegalArgumentException("unknown ticket type: " + ticketType);
        };
        return base.percent(percent);
    }
}

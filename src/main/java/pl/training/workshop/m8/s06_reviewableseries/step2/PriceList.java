package pl.training.workshop.m8.s06_reviewableseries.step2;

import pl.training.workshop.m8.s06_reviewableseries.TicketQuery;
import pl.training.workshop.shared.Money;

/**
 * Krok 2 (commit 2, refaktoryzacja przygotowawcza): Change Signature - {@code discountPercent}
 * dostaje całe zapytanie zamiast samego typu, bo następna reguła potrzebuje daty.
 * <p>
 * "Make the change easy" (Kent Beck): nadal bez zmiany zachowania, więc recenzent sprawdza tylko
 * mechanikę, a dowodem znowu jest test równoważności. Koszt: metoda dostaje więcej danych, niż
 * dziś potrzebuje - uzasadnia to dopiero następny commit.
 */
public final class PriceList {
    public Money price(TicketQuery query) {
        Money base = basePrice(query.format());
        Money price = base.minus(base.percent(discountPercent(query)));
        if (query.start().getHour() < 12) {
            price = price.minus(Money.of("5.00"));
        }
        if (query.row() >= 10) {
            price = price.plus(Money.of("10.00"));
        }
        return price;
    }

    private static Money basePrice(String format) {
        return switch (format) {
            case "IMAX" -> Money.of("40.00");
            case "3D" -> Money.of("32.00");
            default -> Money.of("25.00");
        };
    }

    private static int discountPercent(TicketQuery query) { // było: (String type)
        return switch (query.type()) {
            case "STUDENT" -> 25;
            case "SENIOR" -> 30;
            case "CHILD" -> 40;
            default -> 0;
        };
    }
}

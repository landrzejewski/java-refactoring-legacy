package pl.training.workshop.m8.s06_reviewableseries.step1;

import pl.training.workshop.m8.s06_reviewableseries.TicketQuery;
import pl.training.workshop.shared.Money;

/**
 * Krok 1 (commit 1, refaktoryzacja): Extract Method {@code basePrice} i {@code discountPercent},
 * Money zamiast BigDecimal, Rename {@code q} na {@code query}.
 * <p>
 * Jedna intencja: "refaktoryzacja bez zmiany zachowania". Kilka ruchów mechanicznych mieści się
 * w niej, bo recenzent sprawdza je jednym kryterium. Dowodem jest test równoważności, a nie opis
 * w commicie. Zniżka zwracana jest teraz jako procent, a kwotę liczy {@code Money.percent} -
 * dla cen tej sceny wynik jest identyczny co do grosza.
 * <p>
 * Co zostaje na następny krok: {@code discountPercent} nadal widzi tylko typ biletu.
 */
public final class PriceList {
    public Money price(TicketQuery query) {
        Money base = basePrice(query.format());
        Money price = base.minus(base.percent(discountPercent(query.type())));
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

    private static int discountPercent(String type) {
        return switch (type) {
            case "STUDENT" -> 25;
            case "SENIOR" -> 30;
            case "CHILD" -> 40;
            default -> 0;
        };
    }
}

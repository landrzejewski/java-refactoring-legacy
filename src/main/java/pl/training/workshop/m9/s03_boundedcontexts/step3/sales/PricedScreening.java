package pl.training.workshop.m9.s03_boundedcontexts.step3.sales;

import pl.training.workshop.shared.Money;

/** Seans w języku sprzedaży. Bez zmian względem kroku 1. */
record PricedScreening(Money basePrice, int vipFromRow, Money eventSurcharge) {
    Money priceFor(int seatRow) {
        Money price = seatRow >= vipFromRow ? basePrice.plus(Money.of("10.00")) : basePrice;
        return price.plus(eventSurcharge);
    }
}

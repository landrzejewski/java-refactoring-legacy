package pl.training.workshop.m9.s03_boundedcontexts.step1.sales;

import pl.training.workshop.shared.Money;

/**
 * Seans w języku sprzedaży: ma cenę bazową, próg miejsc VIP i dopłatę za wydarzenie. Nie wie nic
 * o dystrybutorze ani o tygodniu licencji. Wieloznaczne {@code special} zamieniło się tu w kwotę
 * {@code eventSurcharge}.
 */
record PricedScreening(Money basePrice, int vipFromRow, Money eventSurcharge) {
    Money priceFor(int seatRow) {
        Money price = seatRow >= vipFromRow ? basePrice.plus(Money.of("10.00")) : basePrice;
        return price.plus(eventSurcharge);
    }
}

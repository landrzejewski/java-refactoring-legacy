package pl.training.exercises.m3.ex00_delivery_zones.start;

import java.math.BigDecimal;

import pl.training.exercises.m3.ex00_delivery_zones.Parcel;
import pl.training.exercises.m3.ex00_delivery_zones.Zone;

/** Podsumowanie zamówienia. Kopia cennika nr 1: if/else i BigDecimal. */
class CheckoutSummary {

    BigDecimal shipping(Parcel parcel) {
        BigDecimal price;
        if (parcel.zone() == Zone.LOCAL) {
            price = new BigDecimal("9.99");
        } else if (parcel.zone() == Zone.DOMESTIC) {
            price = new BigDecimal("14.99");
        } else {
            price = new BigDecimal("39.99");
        }
        if (parcel.weightKg().compareTo(BigDecimal.TEN) > 0) {
            price = price.add(new BigDecimal("10.00"));
        }
        return price;
    }
}

package pl.training.exercises.m3.ex00_delivery_zones.start;

import java.math.BigDecimal;

import pl.training.exercises.m3.ex00_delivery_zones.Parcel;

/** Etykieta paczki. Kopia cennika nr 2: switch i grosze w int. */
class ShippingLabel {

    String print(String orderId, Parcel parcel) {
        int cents;
        switch (parcel.zone()) {
            case LOCAL:
                cents = 999;
                break;
            case DOMESTIC:
                cents = 1499;
                break;
            default:
                cents = 3999;
        }
        if (parcel.weightKg().doubleValue() > 10.0) {
            cents += 1000;
        }
        return orderId + " | " + parcel.zone() + " | " + parcel.weightKg() + " kg | opłacono "
                + BigDecimal.valueOf(cents, 2);
    }
}

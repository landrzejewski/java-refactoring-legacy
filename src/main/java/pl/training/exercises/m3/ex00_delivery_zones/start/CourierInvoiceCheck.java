package pl.training.exercises.m3.ex00_delivery_zones.start;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.exercises.m3.ex00_delivery_zones.Parcel;
import pl.training.exercises.m3.ex00_delivery_zones.Zone;

/** Kontrola faktur kuriera. Kopia cennika nr 3: mapa i odwrócony warunek wagi. */
class CourierInvoiceCheck {
    private static final Map<Zone, String> TARIFF = Map.of(
            Zone.LOCAL, "9.99",
            Zone.DOMESTIC, "14.99",
            Zone.EU, "39.99");

    boolean matches(Parcel parcel, BigDecimal charged) {
        BigDecimal expected = new BigDecimal(TARIFF.get(parcel.zone()));
        if (!(parcel.weightKg().compareTo(new BigDecimal("10")) <= 0)) {
            expected = expected.add(BigDecimal.TEN);
        }
        return expected.compareTo(charged) == 0;
    }
}

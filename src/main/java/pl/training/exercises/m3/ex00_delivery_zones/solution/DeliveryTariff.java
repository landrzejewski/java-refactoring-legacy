package pl.training.exercises.m3.ex00_delivery_zones.solution;

import java.math.BigDecimal;

import pl.training.exercises.m3.ex00_delivery_zones.Parcel;

/**
 * Jedyny właściciel cennika dostawy. Zmiana ceny strefy albo progu wagi to jedna linia.
 * Celowo bez konfiguracji, wtyczek i refleksji: trzy stałe ceny tego nie potrzebują (KISS, YAGNI).
 */
final class DeliveryTariff {
    private static final BigDecimal HEAVY_FROM_KG = BigDecimal.TEN;
    private static final BigDecimal HEAVY_SURCHARGE = new BigDecimal("10.00");

    BigDecimal price(Parcel parcel) {
        BigDecimal base = switch (parcel.zone()) {
            case LOCAL -> new BigDecimal("9.99");
            case DOMESTIC -> new BigDecimal("14.99");
            case EU -> new BigDecimal("39.99");
        };
        return isHeavy(parcel) ? base.add(HEAVY_SURCHARGE) : base;
    }

    /** Ciężka = powyżej 10 kg; dokładnie 10 kg to jeszcze cena podstawowa. */
    private boolean isHeavy(Parcel parcel) {
        return parcel.weightKg().compareTo(HEAVY_FROM_KG) > 0;
    }
}

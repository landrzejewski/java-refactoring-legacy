package pl.training.exercises.m3.ex00_delivery_zones.solution;

import java.math.BigDecimal;

import pl.training.exercises.m3.ex00_delivery_zones.Parcel;

/** Podsumowanie zamówienia. Cennik zna tylko {@link DeliveryTariff}. */
class CheckoutSummary {
    private final DeliveryTariff tariff;

    CheckoutSummary(DeliveryTariff tariff) {
        this.tariff = tariff;
    }

    BigDecimal shipping(Parcel parcel) {
        return tariff.price(parcel);
    }
}

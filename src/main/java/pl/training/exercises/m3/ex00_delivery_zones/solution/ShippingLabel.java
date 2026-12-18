package pl.training.exercises.m3.ex00_delivery_zones.solution;

import pl.training.exercises.m3.ex00_delivery_zones.Parcel;

/** Etykieta paczki. Cennik zna tylko {@link DeliveryTariff}. */
class ShippingLabel {
    private final DeliveryTariff tariff;

    ShippingLabel(DeliveryTariff tariff) {
        this.tariff = tariff;
    }

    String print(String orderId, Parcel parcel) {
        return orderId + " | " + parcel.zone() + " | " + parcel.weightKg() + " kg | opłacono " + tariff.price(parcel);
    }
}

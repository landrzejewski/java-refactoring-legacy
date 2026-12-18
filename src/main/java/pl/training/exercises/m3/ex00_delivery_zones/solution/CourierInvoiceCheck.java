package pl.training.exercises.m3.ex00_delivery_zones.solution;

import java.math.BigDecimal;

import pl.training.exercises.m3.ex00_delivery_zones.Parcel;

/** Kontrola faktur kuriera. Cennik zna tylko {@link DeliveryTariff}. */
class CourierInvoiceCheck {
    private final DeliveryTariff tariff;

    CourierInvoiceCheck(DeliveryTariff tariff) {
        this.tariff = tariff;
    }

    boolean matches(Parcel parcel, BigDecimal charged) {
        return tariff.price(parcel).compareTo(charged) == 0;
    }
}

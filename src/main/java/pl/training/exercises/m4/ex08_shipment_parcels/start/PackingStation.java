package pl.training.exercises.m4.ex08_shipment_parcels.start;

import java.math.BigDecimal;

import pl.training.exercises.m4.ex08_shipment_parcels.Parcel;

/** Stanowisko pakowania: jedyne miejsce, które pilnuje limitu wagi przesyłki. Nie zmieniaj konstruktora. */
public class PackingStation {
    private static final BigDecimal MAX_SHIPMENT_WEIGHT_KG = new BigDecimal("31.5");

    public PackingStation() {
    }

    public void pack(Shipment shipment, Parcel parcel) {
        if (shipment.totalWeight().add(parcel.weightKg()).compareTo(MAX_SHIPMENT_WEIGHT_KG) > 0) {
            throw new IllegalStateException("przesyłka " + shipment.id() + " przekroczy 31.5 kg");
        }
        shipment.parcels().add(parcel);
        shipment.recalculateWeight();
    }
}

package pl.training.exercises.m4.ex08_shipment_parcels.solution;

import pl.training.exercises.m4.ex08_shipment_parcels.Parcel;

/** Rozwiązanie: limit wagi pilnuje przesyłka, stanowisko tylko wydaje polecenie. */
public class PackingStation {

    public PackingStation() {
    }

    public void pack(Shipment shipment, Parcel parcel) {
        shipment.addParcel(parcel);
    }
}

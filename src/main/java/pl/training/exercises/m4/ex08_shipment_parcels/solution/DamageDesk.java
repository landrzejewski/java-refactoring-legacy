package pl.training.exercises.m4.ex08_shipment_parcels.solution;

/** Rozwiązanie: wyjęcie paczki przez metodę przesyłki. */
public class DamageDesk {

    public DamageDesk() {
    }

    public void removeDamaged(Shipment shipment, String parcelId) {
        shipment.removeParcel(parcelId);
    }
}

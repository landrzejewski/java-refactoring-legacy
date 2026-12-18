package pl.training.exercises.m4.ex08_shipment_parcels.start;

/** Zgłoszenia uszkodzeń: wyjmuje uszkodzoną paczkę z przesyłki. Nie zmieniaj konstruktora. */
public class DamageDesk {

    public DamageDesk() {
    }

    public void removeDamaged(Shipment shipment, String parcelId) {
        shipment.parcels().removeIf(parcel -> parcel.id().equals(parcelId));
        shipment.recalculateWeight();
    }
}

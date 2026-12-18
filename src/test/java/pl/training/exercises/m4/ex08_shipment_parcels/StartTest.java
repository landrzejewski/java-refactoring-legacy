package pl.training.exercises.m4.ex08_shipment_parcels;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m4.ex08_shipment_parcels.start.DamageDesk;
import pl.training.exercises.m4.ex08_shipment_parcels.start.PackingStation;
import pl.training.exercises.m4.ex08_shipment_parcels.start.Shipment;

@DisplayName("m4/ex08 start")
final class StartTest extends ShipmentParcelsContractTest<Shipment> {
    @Override
    protected Shipment newShipment(String id) {
        return new Shipment(id);
    }

    @Override
    protected void pack(Shipment shipment, Parcel parcel) {
        new PackingStation().pack(shipment, parcel);
    }

    @Override
    protected void removeDamaged(Shipment shipment, String parcelId) {
        new DamageDesk().removeDamaged(shipment, parcelId);
    }
}

package pl.training.exercises.m4.ex08_shipment_parcels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m4.ex08_shipment_parcels.solution.DamageDesk;
import pl.training.exercises.m4.ex08_shipment_parcels.solution.PackingStation;
import pl.training.exercises.m4.ex08_shipment_parcels.solution.Shipment;

@DisplayName("m4/ex08 solution")
final class SolutionTest extends ShipmentParcelsContractTest<Shipment> {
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

    /** Świadoma zmiana zachowania w rozwiązaniu: zapis przez getter, który w start działał, teraz rzuca. */
    @Test
    @DisplayName("parcels() jest tylko do odczytu i nie widzi późniejszych zmian")
    void parcelsAreReadOnlyCopy() {
        Shipment shipment = new Shipment("PRZ-9");
        List<Parcel> before = shipment.parcels();
        assertThrows(UnsupportedOperationException.class, () -> before.add(new Parcel("X", BigDecimal.ONE)));
        shipment.addParcel(new Parcel("P1", BigDecimal.ONE));
        assertEquals(List.of(), before);
    }
}

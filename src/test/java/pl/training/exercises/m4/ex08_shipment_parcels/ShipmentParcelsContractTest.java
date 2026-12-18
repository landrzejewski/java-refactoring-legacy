package pl.training.exercises.m4.ex08_shipment_parcels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Paczki w przesyłce, wspólne dla start (Twój kod) i solution.
 *
 * @param <S> klasa {@code Shipment} wariantu
 */
abstract class ShipmentParcelsContractTest<S extends ShipmentView> {

    protected abstract S newShipment(String id);

    protected abstract void pack(S shipment, Parcel parcel);

    protected abstract void removeDamaged(S shipment, String parcelId);

    private static Parcel parcel(String id, String kg) {
        return new Parcel(id, new BigDecimal(kg));
    }

    @Test
    @DisplayName("waga po spakowaniu i po wyjęciu uszkodzonej paczki")
    void weightFollowsPackingAndRemoval() {
        S shipment = newShipment("PRZ-1");
        pack(shipment, parcel("P1", "12.0"));
        pack(shipment, parcel("P2", "7.5"));
        assertEquals(new BigDecimal("19.5"), shipment.totalWeight());
        removeDamaged(shipment, "P1");
        assertEquals(new BigDecimal("7.5"), shipment.totalWeight());
        assertEquals(List.of(parcel("P2", "7.5")), shipment.parcels());
    }

    @Test
    @DisplayName("dokładnie 31.5 kg jeszcze wolno")
    void limitIsInclusive() {
        S shipment = newShipment("PRZ-2");
        pack(shipment, parcel("P1", "30.0"));
        pack(shipment, parcel("P2", "1.5"));
        assertEquals(new BigDecimal("31.5"), shipment.totalWeight());
    }

    /** Łapie przeniesienie limitu z innym komunikatem albo z {@code >=} zamiast {@code >}. */
    @Test
    @DisplayName("ponad 31.5 kg: wyjątek z dokładnym komunikatem, przesyłka bez zmian")
    void overweightIsRejected() {
        S shipment = newShipment("PRZ-3");
        pack(shipment, parcel("P1", "30.0"));
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> pack(shipment, parcel("P2", "1.6")));
        assertEquals("przesyłka PRZ-3 przekroczy 31.5 kg", error.getMessage());
        assertEquals(List.of(parcel("P1", "30.0")), shipment.parcels());
    }
}

package pl.training.exercises.m4.ex06_shipment_address;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** API przesyłki i biurka wysyłek, wspólne dla start (Twój kod) i solution. */
abstract class ShipmentAddressContractTest {

    protected abstract ShipmentView newShipment(String id, String name, String street, String city, String postalCode,
            String country);

    protected abstract Dispatching newDispatchDesk();

    private ShipmentView poznan() {
        return newShipment("PRZ-5", "Anna Nowak", "ul. Lipowa 5", "Poznań", "60-001", "PL");
    }

    private ShipmentView berlin() {
        return newShipment("PRZ-6", "Jan Kowalski", "Hauptstraße 1", "Berlin", "10115", "de");
    }

    @Test
    @DisplayName("gettery przesyłki bez zmian")
    void gettersStillWork() {
        ShipmentView shipment = poznan();
        assertEquals("ul. Lipowa 5", shipment.recipientStreet());
        assertEquals("Poznań", shipment.recipientCity());
        assertEquals("60-001", shipment.recipientPostalCode());
        assertEquals("PL", shipment.recipientCountry());
    }

    @Test
    @DisplayName("etykieta krajowa bez kraju, zagraniczna z krajem wielkimi literami")
    void labels() {
        assertEquals("Anna Nowak\nul. Lipowa 5\n60-001 Poznań", poznan().label());
        assertEquals("Jan Kowalski\nHauptstraße 1\n10115 Berlin, DE", berlin().label());
    }

    @Test
    @DisplayName("przewoźnik: krajowa INPOST, zagraniczna DHL; kraj bez względu na wielkość liter")
    void carrierDependsOnCountry() {
        assertEquals("INPOST", newDispatchDesk().carrierFor(poznan()));
        assertEquals("DHL", newDispatchDesk().carrierFor(berlin()));
        assertEquals("INPOST", newDispatchDesk().carrierFor(newShipment("PRZ-7", "X", "Y", "Gdańsk", "80-001", "pl")));
    }

    /** Łapie przeniesienie strefy bez sprawdzenia kraju: niemiecki kod 10115 dałby STREFA-1. */
    @Test
    @DisplayName("strefa sortowni: pierwsza cyfra kodu krajowego, zagranica osobno")
    void depotZone() {
        assertEquals("STREFA-6", newDispatchDesk().depotZoneFor(poznan()));
        assertEquals("STREFA-ZAGR", newDispatchDesk().depotZoneFor(berlin()));
    }
}

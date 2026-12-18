package pl.training.exercises.m4.ex06_shipment_address;

/** Kontrakt ćwiczenia: wybór przewoźnika i strefy w sortowni. Nie zmieniaj. */
public interface Dispatching {
    String carrierFor(ShipmentView shipment);

    String depotZoneFor(ShipmentView shipment);
}

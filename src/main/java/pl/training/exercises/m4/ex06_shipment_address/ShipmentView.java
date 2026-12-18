package pl.training.exercises.m4.ex06_shipment_address;

/** Kontrakt ćwiczenia: publiczne API przesyłki, z którego korzystają magazyn i kurierzy. Nie zmieniaj. */
public interface ShipmentView {
    String recipientStreet();

    String recipientCity();

    String recipientPostalCode();

    String recipientCountry();

    /** Etykieta adresowa w trzech liniach. */
    String label();
}

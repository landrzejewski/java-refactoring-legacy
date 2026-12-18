package pl.training.exercises.m4.ex08_shipment_parcels;

import java.math.BigDecimal;
import java.util.List;

/** Kontrakt ćwiczenia: odczyt przesyłki. Nie zmieniaj. */
public interface ShipmentView {
    String id();

    List<Parcel> parcels();

    BigDecimal totalWeight();
}

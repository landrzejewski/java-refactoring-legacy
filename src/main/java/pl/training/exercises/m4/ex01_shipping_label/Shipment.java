package pl.training.exercises.m4.ex01_shipping_label;

import java.util.List;

/** Przesyłka do oklejenia. Kontrakt ćwiczenia - nie zmieniaj. */
public record Shipment(String id, String recipient, String address, List<Parcel> parcels) {
}

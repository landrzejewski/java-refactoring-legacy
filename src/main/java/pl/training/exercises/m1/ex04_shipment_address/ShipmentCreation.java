package pl.training.exercises.m1.ex04_shipment_address;

/** Kontrakt ćwiczenia: stara sygnatura tworzenia przesyłki. Zostaje także po wprowadzeniu obiektu adresu. */
public interface ShipmentCreation {
    String createShipment(String street, String city, String zip, boolean fragile, boolean express, double weight);
}

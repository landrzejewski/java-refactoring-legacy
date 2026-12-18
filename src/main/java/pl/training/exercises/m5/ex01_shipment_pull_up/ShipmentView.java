package pl.training.exercises.m5.ex01_shipment_pull_up;

import java.math.BigDecimal;

/**
 * Kontrakt ćwiczenia: przesyłka widziana przez testy. Implementuje go klasa bazowa {@code Shipment}, więc testy
 * wołają każdą przesyłkę przez typ bazowy. Nie zmieniaj go.
 */
public interface ShipmentView {
    String trackingNumber();

    BigDecimal weightKg();

    /** Adres strony śledzenia przesyłki. */
    String trackingUrl();

    /** Etykieta na paczce - zawiera kod przesyłki, który w każdym rodzaju znaczy co innego. */
    String label();
}

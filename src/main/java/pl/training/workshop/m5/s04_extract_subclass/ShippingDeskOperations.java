package pl.training.workshop.m5.s04_extract_subclass;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: formularz dostawy w koszyku, czyli klient tworzący przesyłki. Implementuje go klasa
 * {@code ShippingDesk} każdego wariantu (konstruktor bezparametrowy - nie zmieniaj go). Testy tworzą przesyłki
 * przez ten formularz, bo konstruktor {@code Shipment} znika w trakcie sceny.
 */
public interface ShippingDeskOperations {
    /** {@code floor} ma znaczenie tylko przy wniesieniu; dla zwykłej przesyłki formularz przekazuje {@code null}. */
    ShipmentInfo create(String address, BigDecimal weightKg, boolean carryIn, Integer floor);
}

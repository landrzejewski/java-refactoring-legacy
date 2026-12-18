package pl.training.workshop.m5.s04_extract_subclass;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: przesyłka widziana przez testy. Implementuje go klasa {@code Shipment} każdego wariantu,
 * a więc także jej podklasy. Nie zmieniaj go.
 */
public interface ShipmentInfo {
    BigDecimal cost();

    String label();

    boolean requiresTwoCouriers();
}

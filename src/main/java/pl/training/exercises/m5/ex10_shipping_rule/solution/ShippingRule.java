package pl.training.exercises.m5.ex10_shipping_rule.solution;

import java.math.BigDecimal;

import pl.training.exercises.m5.ex10_shipping_rule.Shipment;

/**
 * Jawny kontrakt reguły: obsługiwany typ podaje reguła, a nie refleksja. Implementacja z konkretnym typem
 * ({@code ShippingRule<ParcelShipment>}) dostaje od kompilatora metodę pomostową {@code surcharge(Shipment)},
 * której katalog nie czyta.
 */
public interface ShippingRule<T extends Shipment> {
    Class<T> supportedType();

    BigDecimal surcharge(T shipment);
}

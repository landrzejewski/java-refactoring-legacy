package pl.training.exercises.m3.ex00_delivery_zones;

import java.math.BigDecimal;

/**
 * Kontrakt ćwiczenia: trzy miejsca, które muszą znać ten sam cennik dostawy. Nie zmieniaj.
 *
 * <p>Cennik: LOCAL 9.99, DOMESTIC 14.99, EU 39.99; paczka cięższa niż 10 kg kosztuje 10.00 więcej
 * (dokładnie 10 kg - bez dopłaty).
 */
public interface DeliveryDocuments {
    /** Koszt dostawy pokazany w podsumowaniu zamówienia. */
    BigDecimal checkoutShipping(Parcel parcel);

    /** Etykieta paczki z kwotą opłaconej dostawy. */
    String label(String orderId, Parcel parcel);

    /** Czy kwota z faktury kuriera zgadza się z naszym cennikiem. */
    boolean courierInvoiceMatches(Parcel parcel, BigDecimal charged);
}

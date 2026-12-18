package pl.training.exercises.m9.ex05_carrier_acl;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Kontrakt ćwiczenia: operacje modułu wysyłki. Punkt wejścia wariantu to {@code ShippingDesk}
 * z konstruktorem bezparametrowym - nie zmieniaj go.
 */
public interface ShippingOperations {
    /** Rejestruje przesyłkę zamówienia u przewoźnika pod numerem {@code parcelRef}. */
    void ship(String orderId, String parcelRef);

    /** Zdarzenie śledzenia od przewoźnika. */
    void onCarrierEvent(CarrierEvent event);

    /** Tekst powiadomienia dla klienta o stanie przesyłki. */
    String customerMessage(String orderId);

    boolean isDelivered(String orderId);

    /** Ostatni dzień na zwrot: 14 dni od doręczenia; pusty, dopóki przesyłka nie jest doręczona. */
    Optional<LocalDate> returnDeadline(String orderId);
}

package pl.training.exercises.m7.ex11_shipping_flags;

import java.math.BigDecimal;

/** Zlecenie wysyłki: przewoźnik, cena dla klienta, etykieta na paczce. Nie zmieniaj. */
public record Shipment(String carrier, BigDecimal price, String label) {
}

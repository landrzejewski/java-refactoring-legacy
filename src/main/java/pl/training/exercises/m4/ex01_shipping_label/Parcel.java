package pl.training.exercises.m4.ex01_shipping_label;

import java.math.BigDecimal;

/** Paczka w przesyłce. Delikatne paczki dostają osobne ostrzeżenie zamiast linii na etykiecie zbiorczej. */
public record Parcel(String id, BigDecimal weightKg, boolean fragile) {
}

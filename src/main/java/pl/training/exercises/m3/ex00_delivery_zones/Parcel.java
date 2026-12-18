package pl.training.exercises.m3.ex00_delivery_zones;

import java.math.BigDecimal;

/** Paczka: strefa i waga w kilogramach. Kontrakt ćwiczenia - nie zmieniaj. */
public record Parcel(Zone zone, BigDecimal weightKg) {
}

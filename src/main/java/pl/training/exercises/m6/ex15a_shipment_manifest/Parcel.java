package pl.training.exercises.m6.ex15a_shipment_manifest;

import java.math.BigDecimal;

/** Paczka w manifeście nadania. */
public record Parcel(String id, String label, BigDecimal weightKg) {
}

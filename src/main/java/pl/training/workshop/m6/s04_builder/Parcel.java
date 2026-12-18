package pl.training.workshop.m6.s04_builder;

import java.math.BigDecimal;

/** Paczka w manifeście kuriera. Wspólna dla wszystkich wariantów sceny. */
public record Parcel(String trackingNumber, BigDecimal weightKg, boolean cashOnDelivery) {
}

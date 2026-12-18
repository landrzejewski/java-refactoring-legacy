package pl.training.exercises.m6.ex15a_shipment_manifest;

import java.util.List;

/** Manifest nadania przekazywany kurierowi. Data odbioru jako tekst ISO ({@code 2026-03-14}), tak jak przychodzi z formularza magazynu. */
public record Manifest(String carrier, List<Parcel> parcels, String pickupDate) {
}

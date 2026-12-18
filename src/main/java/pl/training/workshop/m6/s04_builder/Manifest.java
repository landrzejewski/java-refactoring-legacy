package pl.training.workshop.m6.s04_builder;

import java.time.LocalDate;
import java.util.List;

/** Manifest nadania: lista paczek odbieranych przez kuriera jednego dnia. */
public record Manifest(String id, LocalDate date, Shipper shipper, List<Parcel> parcels) {
}

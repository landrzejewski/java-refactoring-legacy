package pl.training.exercises.m9.ex05_carrier_acl.solution;

import java.time.LocalDate;

/** Nasz zapis zdarzenia śledzenia: stan i data, bez kodów przewoźnika. */
record TrackingUpdate(String parcelRef, ShipmentStatus status, LocalDate date) {
}

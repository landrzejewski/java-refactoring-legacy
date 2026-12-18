package pl.training.workshop.m7.s11_middleman;

/** Stabilny kontrakt sceny: seans w katalogu, z liczbą wolnych miejsc. */
public record Screening(String id, String title, String format, int freeSeats) {
}

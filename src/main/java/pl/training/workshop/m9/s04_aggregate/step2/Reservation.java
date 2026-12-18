package pl.training.workshop.m9.s04_aggregate.step2;

import java.util.List;

/**
 * Krok 2: osobny agregat. O seansie wie tylko tyle, jaki ma identyfikator, więc można go zapisać bez
 * wczytywania seansu.
 */
public record Reservation(String id, String screeningId, String customer, List<String> seats) {
}

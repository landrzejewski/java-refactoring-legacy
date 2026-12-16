package pl.training.workshop.m9.s04_aggregate.step2;

import java.util.List;

/** Osobny agregat. O seansie wie tylko tyle, jaki ma identyfikator. */
public record Reservation(String id, String screeningId, String customer, List<String> seats) {
}

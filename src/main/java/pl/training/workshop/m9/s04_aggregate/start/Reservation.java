package pl.training.workshop.m9.s04_aggregate.start;

import java.util.List;

/**
 * Rezerwacja trzyma cały obiekt seansu, a seans listę rezerwacji: jeden wielki graf obiektów. Żeby zapisać
 * rezerwację, trzeba by wczytać i zablokować seans z wszystkimi rezerwacjami.
 */
public record Reservation(String id, Screening screening, String customer, List<String> seats) {
}

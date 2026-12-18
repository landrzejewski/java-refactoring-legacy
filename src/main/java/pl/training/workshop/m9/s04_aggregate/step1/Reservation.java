package pl.training.workshop.m9.s04_aggregate.step1;

import java.util.List;

/**
 * Krok 1: bez zmian, rezerwacja nadal trzyma cały seans. Lista miejsc jest kopią niezmienną
 * ({@code List.copyOf} w {@code Screening.reserve}).
 */
public record Reservation(String id, Screening screening, String customer, List<String> seats) {
}

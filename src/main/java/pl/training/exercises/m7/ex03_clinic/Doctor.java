package pl.training.exercises.m7.ex03_clinic;

import java.time.DayOfWeek;
import java.util.Set;

/**
 * Lekarz - część kontraktu ćwiczenia.
 *
 * @param specialty   specjalizacja, np. "INTERNIST", "CARDIOLOGIST", "DERMATOLOGIST"
 * @param workingDays dni tygodnia, w które lekarz przyjmuje
 */
public record Doctor(String id, String name, String specialty, Set<DayOfWeek> workingDays) {
}

package pl.training.exercises.m7.ex03_clinic;

/**
 * Pacjent - część kontraktu ćwiczenia.
 *
 * @param phone   numer telefonu w postaci wpisanej w rejestracji, np. "600 100 200" albo "+48 601-200-300"
 * @param insured czy pacjent jest ubezpieczony w NFZ (wtedy za wizytę płaci NFZ)
 */
public record Patient(String id, String name, String phone, boolean insured) {
}

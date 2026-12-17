package pl.training.exercises.m7.ex02_insurance_claim;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Zgłoszenie szkody - część kontraktu ćwiczenia.
 *
 * @param incidentDate dzień zdarzenia
 * @param reportedOn   dzień zgłoszenia
 * @param damageType   rodzaj szkody, np. "FIRE", "THEFT"
 * @param amount       wartość szkody wyceniona przez klienta
 * @param policeReport czy do zgłoszenia dołączono potwierdzenie z policji
 */
public record ClaimRequest(String policyNumber, LocalDate incidentDate, LocalDate reportedOn, String damageType,
                           BigDecimal amount, boolean policeReport) {
}

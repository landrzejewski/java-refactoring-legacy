package pl.training.exercises.m7.ex02_insurance_claim;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Polisa - część kontraktu ćwiczenia. Nie zmieniaj tego typu: korzystają z niego testy.
 *
 * @param validFrom      pierwszy dzień ochrony
 * @param validTo        ostatni dzień ochrony
 * @param coveredDamages rodzaje szkód objęte ochroną, np. "FIRE", "FLOOD", "THEFT"
 * @param sumInsured     najwyższa możliwa wypłata
 * @param deductible     udział własny odejmowany od każdej szkody
 * @param suspended      czy ochrona jest zawieszona (np. za brak opłaty składki)
 */
public record Policy(String number, LocalDate validFrom, LocalDate validTo, List<String> coveredDamages,
                     BigDecimal sumInsured, BigDecimal deductible, boolean suspended) {
}

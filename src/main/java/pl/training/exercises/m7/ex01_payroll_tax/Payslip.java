package pl.training.exercises.m7.ex01_payroll_tax;

import java.math.BigDecimal;
import java.util.List;

/**
 * Pasek wynagrodzenia - część kontraktu ćwiczenia. Wszystkie kwoty mają dwa miejsca po przecinku.
 *
 * @param ppk   wpłata pracownika do PPK potrącona z wynagrodzenia
 * @param notes uwagi dla pracownika, w kolejności, w jakiej powstały
 */
public record Payslip(BigDecimal gross, BigDecimal pension, BigDecimal disability, BigDecimal sickness,
                      BigDecimal health, BigDecimal ppk, BigDecimal taxAdvance, BigDecimal net, List<String> notes) {
}

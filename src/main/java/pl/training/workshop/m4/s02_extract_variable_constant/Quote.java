package pl.training.workshop.m4.s02_extract_variable_constant;

import java.math.BigDecimal;

/** Wynik wyceny. {@code label} musi zawierać ten sam numer co {@code number}. Kontrakt sceny - nie zmieniaj. */
public record Quote(String number, String label, BigDecimal net, BigDecimal vat, BigDecimal gross) {
}

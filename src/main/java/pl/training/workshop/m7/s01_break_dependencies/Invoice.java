package pl.training.workshop.m7.s01_break_dependencies;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Faktura z terminem płatności. Wspólny typ wszystkich wariantów sceny - nie zmieniaj. */
public record Invoice(String number, String email, BigDecimal amount, LocalDate dueDate) {
}

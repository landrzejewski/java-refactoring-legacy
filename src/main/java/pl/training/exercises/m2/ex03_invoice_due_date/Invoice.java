package pl.training.exercises.m2.ex03_invoice_due_date;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Wystawiona faktura. Termin płatności na fakturze to miejsce testowania reguły terminu. Nie zmieniaj. */
public record Invoice(String number, String orderId, BigDecimal amount, LocalDate issueDate, LocalDate dueDate) {
}

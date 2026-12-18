package pl.training.workshop.m4.s01_extract_method;

import java.math.BigDecimal;

/** Pozycja faktury. Kontrakt sceny - nie zmieniaj. */
public record InvoiceLine(String description, BigDecimal amount, boolean paid) {
}

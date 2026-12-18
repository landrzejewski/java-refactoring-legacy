package pl.training.workshop.m3.s02d_isp;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Faktura. Termin płatności: 14 dni od wystawienia. Kontrakt sceny - nie zmieniaj. */
public record Invoice(InvoiceId id, String orderId, BigDecimal amount, LocalDate issued, LocalDate due, boolean paid) {
}

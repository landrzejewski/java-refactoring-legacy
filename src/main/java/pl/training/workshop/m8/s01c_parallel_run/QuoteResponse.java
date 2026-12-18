package pl.training.workshop.m8.s01c_parallel_run;

import java.math.BigDecimal;
import java.time.Instant;

/** Odpowiedź dla klienta: numer oferty, kwota i termin ważności (zależny od bieżącego czasu). */
public record QuoteResponse(String quoteId, BigDecimal total, Instant validUntil) {
}

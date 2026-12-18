package pl.training.workshop.m7.s01_breakdependencies;

import java.time.LocalDateTime;

/**
 * Stabilny kontrakt sceny: opłacona rezerwacja, której może dotyczyć przypomnienie.
 *
 * Ten sam rekord widzą start i wszystkie kroki, więc test może podać te same dane
 * każdemu wariantowi. Pole reminded mówi, czy przypomnienie już wysłano.
 */
public record PaidBooking(String id, String email, String title, LocalDateTime start, boolean reminded) {
}

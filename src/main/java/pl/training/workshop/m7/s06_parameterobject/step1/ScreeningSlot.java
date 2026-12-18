package pl.training.workshop.m7.s06_parameterobject.step1;

import java.time.LocalDate;

/**
 * Krok 1: Parameter Object nazywa pojęcie "termin seansu w sali".
 *
 * Stan przejściowy: rekord bez walidacji i bez zachowania. Dzięki temu wprowadzenie typu
 * niczego nie zmienia w zachowaniu i można je sprawdzić samym testem równoważności.
 */
public record ScreeningSlot(String screeningId, LocalDate date, int hall, String format) {
}

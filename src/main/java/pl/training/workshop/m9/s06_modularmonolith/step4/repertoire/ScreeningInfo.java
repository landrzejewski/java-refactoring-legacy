package pl.training.workshop.m9.s06_modularmonolith.step4.repertoire;

import java.time.LocalDateTime;

/**
 * Krok 4, model opublikowany repertuaru: opis seansu tylko do odczytu. Miejsca zmienia wyłącznie moduł
 * repertuaru przez {@code Screenings.takeSeats} i {@code releaseSeats}.
 */
public record ScreeningInfo(String title, int format, LocalDateTime start, int vipFromRow) {
}

package pl.training.workshop.m9.s06_modularmonolith.step4.repertoire;

import java.time.LocalDateTime;

/** Opublikowany opis seansu. Tylko do odczytu: miejsca zmienia wyłącznie moduł repertuaru. */
public record ScreeningInfo(String title, int format, LocalDateTime start, int vipFromRow) {
}

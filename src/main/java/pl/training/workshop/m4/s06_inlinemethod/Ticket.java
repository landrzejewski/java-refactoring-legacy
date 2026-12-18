package pl.training.workshop.m4.s06_inlinemethod;

import java.time.LocalTime;

/**
 * Stabilny kontrakt sceny: bilet, wspólny dla start i wszystkich kroków.
 *
 * @param format legacy kod formatu: 1 = 2D, 2 = 3D, 3 = IMAX
 * @param start  godzina seansu (przed 12:00 obniżka poranna)
 */
public record Ticket(int format, LocalTime start) {
}

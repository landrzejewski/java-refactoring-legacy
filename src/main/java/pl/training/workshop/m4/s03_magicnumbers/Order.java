package pl.training.workshop.m4.s03_magicnumbers;

import java.time.LocalTime;
import java.util.List;

/**
 * Stabilny kontrakt sceny: zamówienie biletów na jeden seans, wspólne dla start i wszystkich kroków.
 *
 * @param format  legacy kod formatu: 1 = 2D, 2 = 3D, 3 = IMAX
 * @param start   godzina seansu (poranek dostaje obniżkę)
 * @param online  zamówienie przez internet (opłata rezerwacyjna za bilet)
 * @param tickets bilety w zamówieniu; ich liczba decyduje też o zniżce grupowej
 */
public record Order(int format, LocalTime start, boolean online, List<Ticket> tickets) {
}

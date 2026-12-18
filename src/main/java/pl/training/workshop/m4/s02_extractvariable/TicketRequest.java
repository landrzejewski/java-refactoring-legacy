package pl.training.workshop.m4.s02_extractvariable;

import java.time.LocalTime;

/**
 * Stabilny kontrakt sceny: zapytanie o cenę jednego biletu, wspólne dla start i wszystkich kroków.
 * Kody format i type pochodzą ze starego systemu, dlatego są liczbą i napisem, a nie typami.
 *
 * @param format     legacy kod formatu: 1 = 2D, 2 = 3D, 3 = IMAX
 * @param type       legacy kod biletu: "N", "S" (student), "E" (senior), "C" (dziecko)
 * @param start      godzina seansu; przed 12:00 obowiązuje obniżka poranna
 * @param row        rząd miejsca albo {@code null} dla wolnej widowni (bez numerowanych miejsc)
 * @param ownGlasses klient ma własne okulary 3D
 */
public record TicketRequest(int format, String type, LocalTime start, Integer row,
                            boolean ownGlasses) {
}

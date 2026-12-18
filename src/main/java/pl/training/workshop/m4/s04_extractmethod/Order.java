package pl.training.workshop.m4.s04_extractmethod;

import java.time.LocalTime;
import java.util.List;

/**
 * Stabilny kontrakt sceny: zamówienie biletów, wspólne dla start i wszystkich kroków.
 *
 * @param format 2D, 3D albo IMAX
 * @param start  godzina seansu (przed 12:00 cena bazowa jest niższa o 5.00)
 * @param rows   numery rzędów kupionych miejsc (rząd 10 i dalej to VIP)
 */
public record Order(String title, String format, LocalTime start, List<Integer> rows) {
}

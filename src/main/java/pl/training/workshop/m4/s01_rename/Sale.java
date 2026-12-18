package pl.training.workshop.m4.s01_rename;

import java.math.BigDecimal;

/**
 * Stabilny kontrakt sceny: jedna sprzedaż biletów na film, wspólna dla start i wszystkich kroków.
 * Testy budują z niej listę sprzedaży, a raport grupuje ją po tytule.
 *
 * @param online sprzedaż przez internet; zadanie z konfiguracji liczy tylko takie (report.onlineOnly=true)
 */
public record Sale(String title, int tickets, BigDecimal amount, boolean online) {
}

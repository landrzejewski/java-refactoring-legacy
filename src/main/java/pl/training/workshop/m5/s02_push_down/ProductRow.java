package pl.training.workshop.m5.s02_push_down;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Wiersz pliku importu katalogu. Plik ma wspólne kolumny dla wszystkich rodzajów: {@code warrantyMonths} bywa
 * wypełnione także dla kart podarunkowych, {@code expiryDate} jest {@code null} poza żywnością.
 */
public record ProductRow(ProductKind kind, String name, BigDecimal price, int warrantyMonths, LocalDate expiryDate) {
}

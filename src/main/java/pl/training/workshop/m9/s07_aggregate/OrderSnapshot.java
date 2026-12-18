package pl.training.workshop.m9.s07_aggregate;

import java.math.BigDecimal;
import java.util.List;

/**
 * Stan zamówienia widziany przez testy: pozycje w postaci {@code "DESK-01 x2"}, w kolejności dodania.
 *
 * @param status {@code OPEN} albo {@code PAID}
 */
public record OrderSnapshot(String id, String status, List<String> lines, BigDecimal total) {
    public OrderSnapshot {
        lines = List.copyOf(lines);
    }
}

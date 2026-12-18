package pl.training.workshop.m6.s09_composite;

import java.util.List;

/** Zamówienie z pozycjami. Wspólne dla wszystkich wariantów sceny. */
public record Order(String id, List<Line> lines) {
    public Order {
        lines = List.copyOf(lines);
    }
}
